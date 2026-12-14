package rw.cimis.school.service;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.assignment.repository.TeachingAssignmentRepository;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.common.util.PageRequestUtils;
import rw.cimis.school.dto.CopyResultDto;
import rw.cimis.school.dto.CreateStaffRequest;
import rw.cimis.school.dto.StaffDto;
import rw.cimis.school.dto.UpdateStaffRequest;
import rw.cimis.security.domain.AppUser;
import rw.cimis.security.domain.EStaffPosition;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.repository.AppUserRepository;
import rw.cimis.security.service.AccountOps;

/**
 * A Head Teacher's staff screen: teachers and the DOS of their own school.
 *
 * <p>A Head Teacher creates Teacher and DOS accounts only. The Head Teacher account itself, and
 * their own account, stay with the System Administrator, so a school can never lock itself out.
 * Anything that changes what a token may do bumps the token version (CLAUDE.md section 4).
 */
@Service
@RequiredArgsConstructor
public class SchoolStaffService {

    private static final Set<EStaffPosition> MANAGEABLE = EnumSet.of(EStaffPosition.TEACHER, EStaffPosition.DOS);

    private final SchoolContext context;
    private final AppUserRepository userRepository;
    private final AccountOps accountOps;
    private final AuditService auditService;
    private final StaffRosterService rosterService;
    private final TeachingAssignmentRepository assignmentRepository;

    @Transactional(readOnly = true)
    public PageResponseDto<StaffDto> search(final CurrentUserContext caller, final String q,
            final EStaffPosition position, final int page, final int size) {
        final String pattern = q == null || q.isBlank() ? "" : "%" + q.trim().toLowerCase() + "%";
        final Set<EStaffPosition> positions = position == null ? EnumSet.allOf(EStaffPosition.class)
                : EnumSet.of(position);
        return PageResponseDto.from(userRepository.findStaff(context.schoolOf(caller),
                context.selectedYear().getId(), positions, pattern,
                PageRequestUtils.unsortedClamped(page, size)), SchoolStaffService::toDto);
    }

    @Transactional
    public StaffDto create(final CurrentUserContext caller, final CreateStaffRequest request) {
        final UUID schoolId = context.schoolOf(caller);
        requireManageable(request.position());
        final AppUser user = accountOps.newAccount(request.username(), request.temporaryPassword());
        user.setFullName(request.fullName().trim());
        user.setEmail(blankToNull(request.email()));
        user.setPhone(blankToNull(request.phone()));
        user.setPosition(request.position());
        user.setRole(request.position().getRole());
        user.setSchoolId(schoolId);
        userRepository.saveAndFlush(user);
        rosterService.enrol(schoolId, user.getId(), context.selectedYear().getId());
        auditService.record(caller.userId(), "STAFF_CREATED", "app_user", user.getId(),
                user.getUsername() + " as " + user.getPosition());
        return toDto(user);
    }

    @Transactional
    public StaffDto update(final CurrentUserContext caller, final UUID id, final UpdateStaffRequest request) {
        final AppUser user = loadManageable(caller, id);
        requireManageable(request.position());
        final EStaffPosition previous = user.getPosition();
        user.setFullName(request.fullName().trim());
        user.setEmail(blankToNull(request.email()));
        user.setPhone(blankToNull(request.phone()));
        user.setPosition(request.position());
        user.setRole(request.position().getRole());
        final boolean accessChanged = previous != request.position();
        if (accessChanged) {
            accountOps.revokeSessions(user);
        }
        userRepository.saveAndFlush(user);
        auditService.record(caller.userId(), accessChanged ? "STAFF_POSITION_CHANGED" : "STAFF_UPDATED", "app_user",
                id, accessChanged ? previous + " -> " + user.getPosition() : null);
        return toDto(user);
    }

    @Transactional
    public StaffDto resetPassword(final CurrentUserContext caller, final UUID id, final String temporaryPassword) {
        final AppUser user = loadManageable(caller, id);
        accountOps.resetPassword(user, temporaryPassword);
        userRepository.saveAndFlush(user);
        auditService.record(caller.userId(), "STAFF_PASSWORD_RESET", "app_user", id, null);
        return toDto(user);
    }

    @Transactional
    public StaffDto setActive(final CurrentUserContext caller, final UUID id, final boolean active) {
        final AppUser user = loadManageable(caller, id);
        user.setState(active ? EEntityState.ACTIVE : EEntityState.INACTIVE);
        accountOps.revokeSessions(user);
        userRepository.saveAndFlush(user);
        auditService.record(caller.userId(), active ? "STAFF_ACTIVATED" : "STAFF_DEACTIVATED", "app_user", id, null);
        return toDto(user);
    }

    /**
     * Takes a Teacher or DOS off the selected year's staff. Their account and their earlier years
     * stay; they stop appearing on this year's staff list and course-allocation pickers.
     */
    @Transactional
    public void leaveYear(final CurrentUserContext caller, final UUID id) {
        final AppUser user = loadManageable(caller, id);
        final AcademicYear year = context.selectedYear();
        if (assignmentRepository.countActiveForTeacherInYear(id, year.getId()) > 0) {
            throw new BusinessRuleException(user.getFullName() + " still teaches classes in " + year.getName()
                    + ". Hand their courses to another teacher under Course allocation first.");
        }
        if (!rosterService.leave(id, year.getId())) {
            throw new BusinessRuleException(user.getFullName() + " is not on the " + year.getName() + " staff.");
        }
        auditService.record(caller.userId(), "STAFF_LEFT_YEAR", "app_user", id, year.getName());
    }

    /**
     * Brings last year's staff onto the selected year's roster. Deactivated accounts and staff
     * already on this year's roster are skipped.
     */
    @Transactional
    public CopyResultDto copyFromLastYear(final CurrentUserContext caller) {
        final UUID schoolId = context.schoolOf(caller);
        final AcademicYear target = context.selectedYear();
        final AcademicYear source = context.previousYear(target);
        int copied = 0;
        int skipped = 0;
        for (final AppUser user : userRepository.findRoster(schoolId, source.getId(),
                EnumSet.allOf(EStaffPosition.class))) {
            if (rosterService.enrol(schoolId, user.getId(), target.getId())) {
                copied++;
            } else {
                skipped++;
            }
        }
        auditService.record(caller.userId(), "STAFF_COPIED", "academic_year", target.getId(),
                copied + " staff from " + source.getName() + ", " + skipped + " skipped");
        return new CopyResultDto(source.getName(), target.getName(), copied, skipped);
    }

    /** A Teacher or DOS of the caller's school, never the caller and never the Head Teacher. */
    private AppUser loadManageable(final CurrentUserContext caller, final UUID id) {
        final UUID schoolId = context.schoolOf(caller);
        final AppUser user = userRepository.findById(id)
                .filter(u -> schoolId.equals(u.getSchoolId()) && u.getPosition() != null)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member", "id", id));
        if (id.equals(caller.userId())) {
            throw new BusinessRuleException("You cannot change your own account here. Ask a System Administrator.");
        }
        if (!MANAGEABLE.contains(user.getPosition())) {
            throw new BusinessRuleException("The Head Teacher's account is managed by a System Administrator.");
        }
        return user;
    }

    private static void requireManageable(final EStaffPosition position) {
        if (!MANAGEABLE.contains(position)) {
            throw new BusinessRuleException("You can register teachers and a DOS. Ask a System Administrator "
                    + "to change the Head Teacher.");
        }
    }

    static StaffDto toDto(final AppUser u) {
        return new StaffDto(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getPhone(), u.getPosition(),
                u.getPosition() == null ? null : u.getPosition().getLabel(), u.isActive(),
                Boolean.TRUE.equals(u.getMustChangePassword()), u.getLastLoginAt());
    }

    private static String blankToNull(final String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
