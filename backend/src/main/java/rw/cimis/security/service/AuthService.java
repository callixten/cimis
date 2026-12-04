package rw.cimis.security.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.AuthenticationException;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.organization.domain.District;
import rw.cimis.organization.domain.School;
import rw.cimis.organization.domain.Sector;
import rw.cimis.organization.repository.DistrictRepository;
import rw.cimis.organization.repository.SchoolRepository;
import rw.cimis.organization.repository.SectorRepository;
import rw.cimis.security.domain.AppUser;
import rw.cimis.security.dto.AuthUserDto;
import rw.cimis.security.repository.AppUserRepository;

/**
 * Login, current user and password change.
 *
 * <p>One message for every credential failure: telling "no such user" apart from "wrong
 * password" is a username-enumeration oracle.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Invalid username or password";
    /** A well-formed hash nothing matches, verified when the user does not exist (equal timing). */
    private static final String DUMMY_HASH = "$2a$12$NeR0jvj.qDsKXMGqPOWUxODbXLWRk4GK8irysEWbXR2WqRTVqrg1W";

    private final AppUserRepository appUserRepository;
    private final DistrictRepository districtRepository;
    private final SectorRepository sectorRepository;
    private final SchoolRepository schoolRepository;
    private final PasswordService passwordService;
    private final JwtService jwtService;
    private final TokenValidationService tokenValidationService;
    private final LoginAttemptService loginAttemptService;

    public record LoginResult(String token, AuthUserDto user) {
    }

    @Transactional
    public LoginResult login(final String username, final String password) {
        final Optional<AppUser> found = appUserRepository.findByUsernameIgnoreCase(username);
        if (found.isEmpty()) {
            passwordService.matches(password, DUMMY_HASH);
            throw new AuthenticationException(INVALID_CREDENTIALS);
        }
        final AppUser user = found.get();

        if (!EEntityState.ACTIVE.equals(user.getState())) {
            throw new AuthenticationException("This account has been deactivated");
        }
        if (user.isLocked()) {
            throw new AuthenticationException(
                    "Too many failed attempts. Try again later or ask an administrator to unlock the account.");
        }
        if (!passwordService.matches(password, user.getPasswordHash())) {
            // Own transaction: the throw below rolls this one back and would discard the count.
            loginAttemptService.registerFailure(user.getId());
            throw new AuthenticationException(INVALID_CREDENTIALS);
        }

        loginAttemptService.registerSuccess(user);
        log.info("[Security] - LOGIN: username: {}, role: {}", user.getUsername(), user.getRole());
        return new LoginResult(jwtService.issue(user), toDto(user));
    }

    @Transactional(readOnly = true)
    public AuthUserDto currentUser(final UUID userId) {
        return toDto(load(userId));
    }

    /**
     * Revokes every existing session (other devices included) by bumping the token version, and
     * returns a fresh one for the caller.
     */
    @Transactional
    public LoginResult changePassword(final UUID userId, final String currentPassword, final String newPassword) {
        final AppUser user = load(userId);
        if (!passwordService.matches(currentPassword, user.getPasswordHash())) {
            throw new BusinessRuleException("Your current password is not correct.");
        }
        if (passwordService.matches(newPassword, user.getPasswordHash())) {
            throw new BusinessRuleException("Choose a password different from the current one.");
        }
        user.setPasswordHash(passwordService.hash(newPassword));
        user.setMustChangePassword(false);
        user.setTokenVersion(user.getTokenVersion() + 1);
        appUserRepository.saveAndFlush(user);
        tokenValidationService.invalidateAll();
        return new LoginResult(jwtService.issue(user), toDto(user));
    }

    private AppUser load(final UUID userId) {
        return appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    private AuthUserDto toDto(final AppUser user) {
        final School school = user.getSchoolId() == null ? null
                : schoolRepository.findById(user.getSchoolId()).orElse(null);
        final UUID sectorId = school != null ? school.getSectorId() : user.getSectorId();
        final Sector sector = sectorId == null ? null : sectorRepository.findById(sectorId).orElse(null);
        final UUID districtId = sector != null ? sector.getDistrictId() : user.getDistrictId();
        final District district = districtId == null ? null : districtRepository.findById(districtId).orElse(null);

        return new AuthUserDto(user.getId(), user.getUsername(), user.getFullName(), user.getRole(),
                user.getRole().getDescription(), Boolean.TRUE.equals(user.getMustChangePassword()),
                districtId, district == null ? null : district.getName(),
                sectorId, sector == null ? null : sector.getName(),
                user.getSchoolId(), school == null ? null : school.getName(), null);
    }
}
