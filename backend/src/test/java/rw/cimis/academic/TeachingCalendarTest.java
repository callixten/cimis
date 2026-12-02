package rw.cimis.academic;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import rw.cimis.academic.service.TeachingCalendar;

/** Term 1 2026/2027 as seeded: Mon 7 Sep - Fri 18 Dec, mid-term break 26-30 Oct. */
class TeachingCalendarTest {

    private final TeachingCalendar calendar = new TeachingCalendar(LocalDate.of(2026, 9, 7),
            LocalDate.of(2026, 12, 18),
            List.of(new TeachingCalendar.Period(LocalDate.of(2026, 10, 26), LocalDate.of(2026, 10, 30))));

    @Test
    void the_break_is_not_teaching_time() {
        // 15 calendar weeks, one of them the break
        assertThat(calendar.totalWeeks()).isEqualTo(14.0);
        assertThat(calendar.isTeachingDay(LocalDate.of(2026, 10, 28))).isFalse();
        assertThat(calendar.isTeachingDay(LocalDate.of(2026, 10, 31))).isFalse(); // Saturday
    }

    @Test
    void elapsed_and_remaining_split_the_term() {
        final LocalDate today = LocalDate.of(2026, 12, 2);
        assertThat(calendar.elapsedWeeks(today)).isEqualTo(11.6);
        assertThat(calendar.remainingWeeks(today)).isEqualTo(2.4);
    }

    @Test
    void adding_teaching_days_skips_weekends() {
        // Wed 2 Dec + 12 teaching days = Fri 18 Dec
        assertThat(calendar.addTeachingDays(LocalDate.of(2026, 12, 2), 12)).isEqualTo(LocalDate.of(2026, 12, 18));
    }

    @Test
    void week_nine_starts_after_the_break() {
        // Weeks 1-7 run to 23 Oct; the break pushes week 8 to 2 Nov and week 9 to 9 Nov
        assertThat(calendar.startOfTeachingWeek(8)).isEqualTo(LocalDate.of(2026, 11, 2));
        assertThat(calendar.startOfTeachingWeek(9)).isEqualTo(LocalDate.of(2026, 11, 9));
        assertThat(calendar.startOfTeachingWeek(15)).isNull();
    }
}
