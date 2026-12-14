package rw.cimis.academic.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.domain.EYearStatus;
import rw.cimis.academic.repository.AcademicYearRepository;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.BusinessRuleException;

/**
 * Which academic year a request works in. The frontend sends the year chosen in the header's
 * year switch as {@value #HEADER}; without it a request works in the CURRENT year. A PLANNED
 * year cannot be selected: users go back to earlier years, never ahead.
 */
@Component
@RequiredArgsConstructor
public class YearScope {

    public static final String HEADER = "X-Academic-Year";

    private final AcademicYearRepository yearRepository;

    /** The year an administrator opened as current. */
    public AcademicYear current() {
        return yearRepository.findFirstByStatusAndState(EYearStatus.CURRENT, EEntityState.ACTIVE)
                .orElseThrow(() -> new BusinessRuleException(
                        "No academic year is open yet. Ask a System Administrator to open one."));
    }

    /** The year the caller selected, or the current one. */
    public AcademicYear selected() {
        final String header = headerValue();
        if (header == null || header.isBlank()) {
            return current();
        }
        final UUID id;
        try {
            id = UUID.fromString(header.trim());
        } catch (final IllegalArgumentException e) {
            throw new BusinessRuleException("The selected academic year is not valid. Pick a year again.");
        }
        return open(id);
    }

    /** A year a user may work in: the current one or an earlier, closed one. */
    public AcademicYear open(final UUID academicYearId) {
        return yearRepository.findById(academicYearId)
                .filter(AcademicYear::isSelectable)
                .orElseThrow(() -> new BusinessRuleException(
                        "That academic year is not open yet. Pick the current year or an earlier one."));
    }

    /** The year before the given one, if any. */
    public Optional<AcademicYear> previous(final AcademicYear year) {
        return yearRepository.findFirstByStartDateBeforeAndStateOrderByStartDateDesc(year.getStartDate(),
                EEntityState.ACTIVE);
    }

    private static String headerValue() {
        return RequestContextHolder.getRequestAttributes() instanceof final ServletRequestAttributes attributes
                ? attributes.getRequest().getHeader(HEADER)
                : null;
    }
}
