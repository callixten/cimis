package rw.cimis.admin.service;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.admin.dto.AdminUserDto;
import rw.cimis.admin.dto.BulkResetPasswordRequest;
import rw.cimis.admin.dto.BulkResetResultDto;
import rw.cimis.admin.dto.CreateUserRequest;
import rw.cimis.admin.dto.RoleDto;
import rw.cimis.admin.dto.UpdateUserRequest;
import rw.cimis.admin.mapper.AdminUserMapper;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.BaseEntity;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.common.util.PageRequestUtils;
import rw.cimis.organization.repository.DistrictRepository;
import rw.cimis.organization.repository.SchoolRepository;
import rw.cimis.organization.repository.SectorRepository;
import rw.cimis.school.service.StaffRosterService;
import rw.cimis.security.domain.AppUser;
import rw.cimis.security.domain.EUserRole;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.repository.AppUserRepository;
import rw.cimis.security.domain.EStaffPosition;
import rw.cimis.security.service.AccountOps;

/**
 * Accounts and role assignment.
 *
 * <p>Roles are a fixed set ({@link EUserRole}, guarded by a CHECK), so "managing roles" means
 * assigning them. Anything that changes what a token may do - role, scope, password, deactivation
 * - bumps {@code token_version} and evicts the token cache, so existing sessions end at once.
 * An administrator can never deactivate their own account or change their own role.
 */
@Service
@RequiredArgsConstructor
public class AdminUserService {

    private static final Map<EUserRole, String> RESPONSIBILITIES = Map.of(
            EUserRole.SYSTEM_ADMIN, "Accounts, roles, curriculum data, configuration and system operations.",
            EUserRole.NATIONAL_ADMIN, "National dashboards and reports across every district.",
            EUserRole.DISTRICT_ADMIN, "Monitors the sectors and schools of one district.",
            EUserRole.SECTOR_ADMIN, "Monitors the schools of one sector.",
            EUserRole.HEAD_TEACHER, "Validates or returns the teaching records of one school.",
            EUserRole.TEACHER, "Records lessons for their own classes and follows their syllabus.");

    private final AppUserRepository userRepository;
    private final DistrictRepository districtRepository;
    private final SectorRepository sectorRepository;
    private final SchoolRepository schoolRepository;
    private final AccountOps accountOps;
    private final AuditService auditService;
    private final StaffRosterService rosterService;

    @Transactional(readOnly = true)
    public PageResponseDto<AdminUserDto> search(final String q, final EUserRole role, final EEntityState state,
            final UUID districtId, final UUID sectorId, final UUID schoolId, final int page, final int size) {
        final String pattern = q == null || q.isBlank() ? "" : "%" + q.trim().toLowerCase() + "%";
        return PageResponseDto.from(userRepository.search(pattern, text(role), text(state), text(districtId),
                text(sectorId), text(schoolId), PageRequestUtils.unsortedClamped(page, size)),
                AdminUserMapper::toDto);
    }

    @Transactional(readOnly = true)
    public AdminUserDto get(final UUID id) {
        return view(id);
    }

    /** Bounded by construction: one row per role. */
    @Transactional(readOnly = true)
    public java.util.List<RoleDto> roles() {
        final Map<EUserRole, Long> counts = userRepository.countActiveByRole().stream()
                .collect(Collectors.toMap(AppUserRepository.RoleCount::getRole, AppUserRepository.RoleCount::getUsers));
        return Arrays.stream(EUserRole.values())
                .map(r -> new RoleDto(r, r.getDescription(), r.getScopeLevel(), RESPONSIBILITIES.get(r),
                        counts.getOrDefault(r, 0L)))
                .toList();
    }

    @Transactional
    public AdminUserDto create(final CurrentUserContext caller, final CreateUserRequest request) {
        final AppUser user = accountOps.newAccount(request.username(), request.temporaryPassword());
        applyProfile(user, request.fullName(), request.email(), request.phone());
        applyScope(user, request.role(), request.districtId(), request.sectorId(), request.schoolId());
        userRepository.saveAndFlush(user);
        joinRoster(user);

        auditService.record(caller.userId(), "USER_CREATED", "app_user", user.getId(),
                user.getUsername() + " as " + user.getRole());
        return view(user.getId());
    }

    @Transactional
    public AdminUserDto update(final CurrentUserContext caller, final UUID id, final UpdateUserRequest request) {
        final AppUser user = load(id);
        if (caller.userId().equals(id) && request.role() != user.getRole()) {
            throw new BusinessRuleException("You cannot change your own role. Ask another System Administrator.");
        }
        final EUserRole previousRole = user.getRole();
        final UUID[] previousScope = { user.getDistrictId(), user.getSectorId(), user.getSchoolId() };

        applyProfile(user, request.fullName(), request.email(), request.phone());
        applyScope(user, request.role(), request.districtId(), request.sectorId(), request.schoolId());
        final boolean accessChanged = previousRole != user.getRole()
                || !Objects.equals(previousScope[0], user.getDistrictId())
                || !Objects.equals(previousScope[1], user.getSectorId())
                || !Objects.equals(previousScope[2], user.getSchoolId());
        if (accessChanged) {
            revokeSessions(user);
        }
        userRepository.saveAndFlush(user);
        joinRoster(user);

        auditService.record(caller.userId(), accessChanged ? "USER_ACCESS_CHANGED" : "USER_UPDATED", "app_user", id,
                accessChanged ? previousRole + " -> " + user.getRole() : null);
        return view(id);
    }

    @Transactional
    public AdminUserDto resetPassword(final CurrentUserContext caller, final UUID id, final String temporaryPassword,
            final boolean mustChange) {
        final AppUser user = load(id);
        accountOps.resetPassword(user, temporaryPassword, mustChange);
        userRepository.saveAndFlush(user);
        auditService.record(caller.userId(), "USER_PASSWORD_RESET", "app_user", id,
                mustChange ? "must change at next sign-in" : "may keep the password");
        return view(id);
    }

    /**
     * One temporary password for every active account of a level, optionally within a district,
     * sector or school. Never the caller, and never System Administrators: their accounts are
     * reset one at a time, so no single action can lock out every administrator.
     */
    @Transactional
    public BulkResetResultDto resetPasswords(final CurrentUserContext caller, final BulkResetPasswordRequest r) {
        if (r.role() == EUserRole.SYSTEM_ADMIN) {
            throw new BusinessRuleException("Reset System Administrator passwords one account at a time.");
        }
        final java.util.List<AppUser> users = userRepository.findAllById(userRepository.findIdsInScope("",
                r.role().name(), EEntityState.ACTIVE.name(), text(r.districtId()), text(r.sectorId()),
                text(r.schoolId()))).stream().filter(u -> !u.getId().equals(caller.userId())).toList();
        if (users.isEmpty()) {
            throw new BusinessRuleException("No active accounts match that level and area. Change the filters.");
        }
        accountOps.resetPasswords(users, r.temporaryPassword(), r.mustChangeOrDefault());
        userRepository.saveAllAndFlush(users);
        auditService.record(caller.userId(), "USER_PASSWORDS_RESET", "app_user", null,
                users.size() + " " + r.role() + " account(s)" + scopeNote(r)
                        + (r.mustChangeOrDefault() ? ", must change at next sign-in" : ", may keep the password"));
        return new BulkResetResultDto(users.size());
    }

    private static String scopeNote(final BulkResetPasswordRequest r) {
        if (r.schoolId() != null) {
            return " in school " + r.schoolId();
        }
        if (r.sectorId() != null) {
            return " in sector " + r.sectorId();
        }
        return r.districtId() != null ? " in district " + r.districtId() : " nationwide";
    }

    @Transactional
    public AdminUserDto setActive(final CurrentUserContext caller, final UUID id, final boolean active) {
        final AppUser user = load(id);
        if (!active && caller.userId().equals(id)) {
            throw new BusinessRuleException("You cannot deactivate your own account.");
        }
        user.setState(active ? EEntityState.ACTIVE : EEntityState.INACTIVE);
        revokeSessions(user);
        userRepository.saveAndFlush(user);
        auditService.record(caller.userId(), active ? "USER_ACTIVATED" : "USER_DEACTIVATED", "app_user", id, null);
        return view(id);
    }

    @Transactional
    public AdminUserDto unlock(final CurrentUserContext caller, final UUID id) {
        final AppUser user = load(id);
        user.setFailedLoginCount((short) 0);
        user.setLockedUntil(null);
        userRepository.saveAndFlush(user);
        auditService.record(caller.userId(), "USER_UNLOCKED", "app_user", id, null);
        return view(id);
    }

    /** School staff join the current year's roster of their school (Staff screen). */
    private void joinRoster(final AppUser user) {
        if (user.getSchoolId() != null && user.getPosition() != null) {
            rosterService.enrolInCurrentYear(user.getSchoolId(), user.getId());
        }
    }

    private void applyProfile(final AppUser user, final String fullName, final String email, final String phone) {
        user.setFullName(fullName.trim());
        user.setEmail(blankToNull(email));
        user.setPhone(blankToNull(phone));
    }

    /**
     * Keeps exactly the scope id the role needs, mirroring {@code ck_app_user_scope}, and refuses
     * a missing or inactive unit with a sentence the administrator can act on.
     */
    private void applyScope(final AppUser user, final EUserRole role, final UUID districtId, final UUID sectorId,
            final UUID schoolId) {
        if (user.getRole() != role) {
            // A school account keeps its position (e.g. DOS) unless the role itself changes.
            user.setPosition(EStaffPosition.defaultFor(role));
        }
        user.setRole(role);
        user.setDistrictId(null);
        user.setSectorId(null);
        user.setSchoolId(null);
        switch (role.getScopeLevel()) {
            case NATIONAL -> {
                // No organisational scope.
            }
            case DISTRICT -> user.setDistrictId(requireActive(districtId,
                    districtId == null ? null : districtRepository.findById(districtId).orElse(null),
                    "district", role));
            case SECTOR -> user.setSectorId(requireActive(sectorId,
                    sectorId == null ? null : sectorRepository.findById(sectorId).orElse(null), "sector", role));
            case SCHOOL -> user.setSchoolId(requireActive(schoolId,
                    schoolId == null ? null : schoolRepository.findById(schoolId).orElse(null), "school", role));
        }
    }

    private static UUID requireActive(final UUID id, final BaseEntity unit, final String kind, final EUserRole role) {
        if (id == null) {
            throw new BusinessRuleException("Choose the " + kind + " for a " + role.getDescription() + ".");
        }
        if (unit == null || !unit.isActive()) {
            throw new BusinessRuleException("That " + kind + " does not exist or has been deactivated.");
        }
        return id;
    }

    private void revokeSessions(final AppUser user) {
        accountOps.revokeSessions(user);
    }

    private AppUser load(final UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    private AdminUserDto view(final UUID id) {
        return AdminUserMapper.toDto(userRepository.findUserView(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id)));
    }

    private static String text(final Object value) {
        return value == null ? "" : value.toString();
    }

    private static String blankToNull(final String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
