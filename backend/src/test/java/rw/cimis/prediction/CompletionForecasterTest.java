package rw.cimis.prediction;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import rw.cimis.prediction.service.CompletionForecaster;
import rw.cimis.prediction.service.CompletionForecaster.Result;
import rw.cimis.progress.domain.EProgressStatus;

/** The worked examples of proposal section 9, plus the edges the rules must not get wrong. */
class CompletionForecasterTest {

    private static final double MARGIN = 0.15;

    @Test
    void completion_percent_matches_the_proposal_example() {
        // 120 planned, 72 validated -> 60 %
        assertThat(CompletionForecaster.percent(72, 120)).isEqualTo(60);
    }

    @Test
    void percent_is_capped_and_safe_on_an_empty_plan() {
        assertThat(CompletionForecaster.percent(130, 120)).isEqualTo(100);
        assertThat(CompletionForecaster.percent(5, 0)).isZero();
    }

    @Test
    void weeks_needed_matches_the_proposal_example() {
        // 48 remaining at 6 periods/week -> 8 weeks; 10 weeks left leaves the margin intact
        final Result r = CompletionForecaster.forecast(120, 72, 24, 4.0, 10.0, MARGIN);
        assertThat(r.remainingPeriods()).isEqualTo(48);
        assertThat(r.averagePeriodsPerWeek()).isEqualTo(6.0);
        assertThat(r.weeksNeeded()).isEqualTo(8.0);
        assertThat(r.status()).isEqualTo(EProgressStatus.ON_TRACK);
    }

    @Test
    void at_risk_when_the_forecast_eats_into_the_margin() {
        // 8 weeks needed, 9 left: fits, but 8 > 9 * 0.85 = 7.65
        assertThat(CompletionForecaster.forecast(120, 72, 24, 4.0, 9.0, MARGIN).status())
                .isEqualTo(EProgressStatus.AT_RISK);
    }

    @Test
    void behind_when_the_forecast_passes_the_deadline() {
        assertThat(CompletionForecaster.forecast(120, 72, 24, 4.0, 7.0, MARGIN).status())
                .isEqualTo(EProgressStatus.BEHIND);
    }

    @Test
    void behind_when_work_remains_and_nothing_was_validated_recently() {
        final Result r = CompletionForecaster.forecast(120, 72, 0, 4.0, 10.0, MARGIN);
        assertThat(r.status()).isEqualTo(EProgressStatus.BEHIND);
        assertThat(r.weeksNeeded()).isNull();
    }

    @Test
    void no_forecast_on_the_first_day_of_term() {
        final Result r = CompletionForecaster.forecast(120, 0, 0, 0.0, 14.0, MARGIN);
        assertThat(r.forecastable()).isFalse();
        assertThat(r.status()).isEqualTo(EProgressStatus.ON_TRACK);
    }

    @Test
    void finished_is_on_track_even_after_the_term_ends() {
        final Result r = CompletionForecaster.forecast(120, 120, 0, 4.0, 0.0, MARGIN);
        assertThat(r.remainingPeriods()).isZero();
        assertThat(r.status()).isEqualTo(EProgressStatus.ON_TRACK);
    }
}
