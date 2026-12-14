package rw.cimis.school.service;

import java.util.UUID;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.domain.ClassGroup;
import rw.cimis.academic.repository.ClassGroupRepository;
import rw.cimis.academic.service.YearScope;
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

    private final YearScope yearScope;
    private final ClassGroupRepository classRepository;

    public UUID schoolOf(final CurrentUserContext caller) {
        if (caller.schoolId() == null) {
            throw new AccessDeniedException("This screen is for a school's Head Teacher or DOS.");
        }
        return caller.schoolId();
    }

    /** The year the caller selected in the header's year switch, else the current one. */
    public AcademicYear selectedYear() {
        return yearScope.selected();
    }

    /** The given year (an explicit API parameter), or the selected one when none is given. */
    public UUID yearOrSelected(final UUID academicYearId) {
        return academicYearId != null ? requireYear(academicYearId).getId() : selectedYear().getId();
    }

    /** The year before the given one, the source of "Copy from last year". */
    public AcademicYear previousYear(final AcademicYear year) {
        return yearScope.previous(year).orElseThrow(() -> new BusinessRuleException(
                "There is no earlier academic year to copy from."));
    }

    /** A year users may work in: current or closed, never planned. */
    public AcademicYear requireYear(final UUID academicYearId) {
        return yearScope.open(academicYearId);
    }

    /** A class of the caller's school; another school's class is reported as not found. */
    public ClassGroup requireClass(final UUID schoolId, final UUID classGroupId) {
        return classRepository.findById(classGroupId)
                .filter(c -> c.getSchoolId().equals(schoolId))
                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", classGroupId));
    }
}
