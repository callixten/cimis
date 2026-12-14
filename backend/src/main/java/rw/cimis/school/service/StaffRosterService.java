package rw.cimis.school.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.EYearStatus;
import rw.cimis.academic.repository.AcademicYearRepository;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.school.domain.SchoolStaffYear;
import rw.cimis.school.repository.SchoolStaffYearRepository;

/**
 * Who is on a school's staff in a given academic year. Accounts outlive years; the roster says
 * who works at the school this year. Joins the caller's transaction.
 */
@Service
@RequiredArgsConstructor
public class StaffRosterService {

    private final SchoolStaffYearRepository rosterRepository;
    private final AcademicYearRepository yearRepository;

    public boolean isOnRoster(final UUID userId, final UUID academicYearId) {
        return rosterRepository.findByUserIdAndAcademicYearIdAndState(userId, academicYearId, EEntityState.ACTIVE)
                .isPresent();
    }

    /**
     * Puts the user on the school's roster for the year; false when they already were. A user
     * moved to another school is moved on that year's roster too.
     */
    @Transactional
    public boolean enrol(final UUID schoolId, final UUID userId, final UUID academicYearId) {
        final SchoolStaffYear existing = rosterRepository
                .findByUserIdAndAcademicYearIdAndState(userId, academicYearId, EEntityState.ACTIVE).orElse(null);
        if (existing != null) {
            if (existing.getSchoolId().equals(schoolId)) {
                return false;
            }
            existing.setSchoolId(schoolId);
            rosterRepository.saveAndFlush(existing);
            return true;
        }
        final SchoolStaffYear row = new SchoolStaffYear();
        row.setSchoolId(schoolId);
        row.setUserId(userId);
        row.setAcademicYearId(academicYearId);
        rosterRepository.saveAndFlush(row);
        return true;
    }

    /** An account an administrator gives a school joins the current year's roster, if one is open. */
    @Transactional
    public void enrolInCurrentYear(final UUID schoolId, final UUID userId) {
        yearRepository.findFirstByStatusAndState(EYearStatus.CURRENT, EEntityState.ACTIVE)
                .ifPresent(year -> enrol(schoolId, userId, year.getId()));
    }

    /** Takes the user off the year's roster; false when they were not on it. */
    @Transactional
    public boolean leave(final UUID userId, final UUID academicYearId) {
        return rosterRepository.findByUserIdAndAcademicYearIdAndState(userId, academicYearId, EEntityState.ACTIVE)
                .map(row -> {
                    row.setState(EEntityState.INACTIVE);
                    rosterRepository.saveAndFlush(row);
                    return true;
                })
                .orElse(false);
    }
}
