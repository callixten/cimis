package rw.cimis.academic.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/**
 * Counts teaching time inside one term.
 *
 * <p>A teaching day is a Monday-Friday date inside the term that falls in no calendar break. A
 * teaching week is five teaching days, so a term with a one-week mid-term break has one teaching
 * week fewer than its calendar span - which is what "weeks remaining" must mean when it is
 * compared with a teacher's pace.
 *
 * <p>Pure and immutable: the prediction rules are tested against it without a database.
 */
public final class TeachingCalendar {

    public static final int DAYS_PER_WEEK = 5;

    private final LocalDate termStart;
    private final LocalDate termEnd;
    private final List<Period> breaks;

    /** An inclusive date range with no teaching. */
    public record Period(LocalDate start, LocalDate end) {
        boolean contains(final LocalDate date) {
            return !date.isBefore(start) && !date.isAfter(end);
        }
    }

    public TeachingCalendar(final LocalDate termStart, final LocalDate termEnd, final List<Period> breaks) {
        if (termEnd.isBefore(termStart)) {
            throw new IllegalArgumentException("Term ends before it starts");
        }
        this.termStart = termStart;
        this.termEnd = termEnd;
        this.breaks = List.copyOf(breaks);
    }

    public LocalDate termStart() {
        return termStart;
    }

    public LocalDate termEnd() {
        return termEnd;
    }

    public boolean isTeachingDay(final LocalDate date) {
        if (date.isBefore(termStart) || date.isAfter(termEnd)) {
            return false;
        }
        final DayOfWeek dow = date.getDayOfWeek();
        if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
            return false;
        }
        return breaks.stream().noneMatch(b -> b.contains(date));
    }

    /** Teaching days in {@code [from, to]}, clamped to the term. Zero when the range is empty. */
    public int teachingDays(final LocalDate from, final LocalDate to) {
        final LocalDate start = from.isBefore(termStart) ? termStart : from;
        final LocalDate end = to.isAfter(termEnd) ? termEnd : to;
        int days = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            if (isTeachingDay(d)) {
                days++;
            }
        }
        return days;
    }

    public double totalWeeks() {
        return weeks(teachingDays(termStart, termEnd));
    }

    /** Teaching weeks from the start of term up to and including {@code today}. */
    public double elapsedWeeks(final LocalDate today) {
        return weeks(teachingDays(termStart, today));
    }

    /** Teaching weeks after {@code today} until the end of term. */
    public double remainingWeeks(final LocalDate today) {
        return weeks(teachingDays(today.plusDays(1), termEnd));
    }

    /**
     * The date on which {@code teachingDays} more days of teaching, counted after {@code from},
     * are done. Runs past the term end on plain weekdays, so a forecast that overshoots the term
     * still gets a date (ignoring the holidays between terms, which the deadline check does not
     * need).
     */
    public LocalDate addTeachingDays(final LocalDate from, final int teachingDays) {
        LocalDate d = from;
        int left = teachingDays;
        while (left > 0) {
            d = d.plusDays(1);
            final boolean counts = d.isAfter(termEnd)
                    ? d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY
                    : isTeachingDay(d);
            if (counts) {
                left--;
            }
        }
        return d;
    }

    /** The first teaching day of teaching week {@code weekNo} (1-based), or null past the term. */
    public LocalDate startOfTeachingWeek(final int weekNo) {
        final int dayIndex = (weekNo - 1) * DAYS_PER_WEEK;
        int seen = 0;
        for (LocalDate d = termStart; !d.isAfter(termEnd); d = d.plusDays(1)) {
            if (isTeachingDay(d)) {
                if (seen == dayIndex) {
                    return d;
                }
                seen++;
            }
        }
        return null;
    }

    private static double weeks(final int teachingDays) {
        return teachingDays / (double) DAYS_PER_WEEK;
    }
}
