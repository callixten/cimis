package rw.cimis.security.service;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.security.domain.AppUser;
import rw.cimis.security.repository.AppUserRepository;

/**
 * Account steps shared by the System Administrator's account screens and a Head Teacher's staff
 * screens, so both hash, reset and revoke in exactly the same way (CLAUDE.md section 4).
 */
@Component
@RequiredArgsConstructor
public class AccountOps {

    private final AppUserRepository userRepository;
    private final PasswordService passwordService;
    private final TokenValidationService tokenValidationService;

    /** A new, unsaved account holding a temporary password its owner must replace at first sign-in. */
    public AppUser newAccount(final String username, final String temporaryPassword) {
        final String name = username.trim();
        if (userRepository.findByUsernameIgnoreCase(name).isPresent()) {
            throw new BusinessRuleException("That username is already taken.");
        }
        final AppUser user = new AppUser();
        user.setUsername(name);
        user.setPasswordHash(passwordService.hash(temporaryPassword));
        user.setMustChangePassword(Boolean.TRUE);
        return user;
    }

    /** Sets a temporary password, clears a lockout and ends every session the account holds. */
    public void resetPassword(final AppUser user, final String temporaryPassword) {
        user.setPasswordHash(passwordService.hash(temporaryPassword));
        user.setMustChangePassword(Boolean.TRUE);
        user.setFailedLoginCount((short) 0);
        user.setLockedUntil(null);
        revokeSessions(user);
    }

    /** Ends every session: the token version moves on and cached token checks are dropped. */
    public void revokeSessions(final AppUser user) {
        user.setTokenVersion(user.getTokenVersion() + 1);
        tokenValidationService.invalidateAll();
    }
}
