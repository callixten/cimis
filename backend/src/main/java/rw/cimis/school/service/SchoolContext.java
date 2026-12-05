package rw.cimis.school.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.UUID;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.domain.ClassGroup;
import rw.cimis.academic.repository.AcademicYearRepository;
import rw.cimis.academic.repository.ClassGroupRepository;
import rw.cimis.academic.service.CalendarService;
import rw.cimis.common.exception.AccessDeniedException;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.security.model.CurrentUserContext;

/**
 * The one place the school screens learn which school they act on: always the caller's own,
 * from the token (or the school a System Administrator is viewing as). No endpoint takes a school
 * id, and a row of another school answers 404, exactly like a row that does not exist.
 */
@Component
@RequiredArgsConstructor
public class SchoolContext {

    private final AcademicYearRepository yearRepository;
    private final ClassGroupRepository classRepository;
    private final CalendarService calendarService;

    public UUID schoolOf(final CurrentUserContext caller) {
        if (caller.schoolId() == null) {
            throw new AccessDeniedException("This screen is for a school's Head Teacher or DOS.");
        }
        return caller.schoolId();
    }

    /** The year containing today, else the latest that has started, else the newest. */
    public AcademicYear currentYear() {
        final LocalDate today = calendarService.today();
        final var years = yearRepository.findAllByOrderByStartDateDesc().stream().filter(AcademicYear::isActive)
                .toList();
        return years.stream()
                .filter(y -> !today.isBefore(y.getStartDate()) && !today.isAfter(y.getEndDate()))
                .findFirst()
                .or(() -> years.stream().filter(y -> !today.isBefore(y.getStartDate()))
                        .max(Comparator.comparing(AcademicYear::getStartDate)))
                .or(() -> years.stream().findFirst())
                .orElseThrow(() -> new BusinessRuleException(
                        "No academic year exists yet. Ask a System Administrator to create one."));
    }

    /** The given year, or the current one when none is given. */
    public UUID yearOrCurrent(final UUID academicYearId) {
        return academicYearId != null ? requireYear(academicYearId).getId() : currentYear().getId();
    }

    public AcademicYear requireYear(final UUID academicYearId) {
        return yearRepository.findById(academicYearId)
                .filter(AcademicYear::isActive)
                .orElseThrow(() -> new BusinessRuleException("That academic year does not exist or is closed."));
    }

    /** A class of the caller's school; another school's class is reported as not found. */
    public ClassGroup requireClass(final UUID schoolId, final UUID classGroupId) {
        return classRepository.findById(classGroupId)
                .filter(c -> c.getSchoolId().equals(schoolId))
                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", classGroupId));
    }
}
