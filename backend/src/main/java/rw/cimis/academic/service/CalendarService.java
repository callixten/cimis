package rw.cimis.academic.service;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.domain.Term;
import rw.cimis.academic.repository.AcademicYearRepository;
import rw.cimis.academic.repository.CalendarBreakRepository;
import rw.cimis.academic.repository.TermRepository;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.BusinessRuleException;

/** Resolves "the current term" from the Kigali business clock. */
@Service
@RequiredArgsConstructor
public class CalendarService {

    private final Clock businessClock;
    private final TermRepository termRepository;
    private final AcademicYearRepository academicYearRepository;
    private final CalendarBreakRepository calendarBreakRepository;

    public LocalDate today() {
        return LocalDate.now(businessClock);
    }

    /**
     * The term containing today; between terms, the next one to start; after the last
     * configured term, the most recent one (so the dashboards still show its final figures).
     */
    @Transactional(readOnly = true)
    public TermCalendar currentTerm() {
        final Term term = termRepository.findOrderedForDay(today()).stream().findFirst()
                .orElseThrow(() -> new BusinessRuleException(
                        "No academic calendar is configured yet. Ask a system administrator to add the terms."));
        return calendarFor(term);
    }

    @Transactional(readOnly = true)
    public TermCalendar calendarFor(final Term term) {
        final AcademicYear year = academicYearRepository.findById(term.getAcademicYearId()).orElseThrow();
        final TeachingCalendar calendar = new TeachingCalendar(term.getStartDate(), term.getEndDate(),
                calendarBreakRepository.findByTermIdAndState(term.getId(), EEntityState.ACTIVE).stream()
                        .map(b -> new TeachingCalendar.Period(b.getStartDate(), b.getEndDate()))
                        .toList());
        return new TermCalendar(year, term, calendar);
    }
}
