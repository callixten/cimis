package rw.cimis.prediction.service;

import rw.cimis.progress.domain.EProgressStatus;

/**
 * The rule-based completion forecast of proposal section 9.2, kept pure so every rule is a unit
 * test away from being checked.
 *
 * <pre>
 *   remaining periods  = planned - completed (validated only)
 *   pace               = validated periods in the recent window / teaching weeks in the window
 *   weeks needed       = remaining periods / pace
 *
 *   ON_TRACK  weeks needed fits inside the teaching weeks left, with the margin to spare
 *   AT_RISK   it fits, but only by eating into the margin
 *   BEHIND    it does not fit - or there is work left and no recent pace at all
 * </pre>
 *
 * <p>Deliberately not machine learning (proposal section 9.2): a head teacher must be able to
 * redo the arithmetic on paper and get the same answer.
 */
public final class CompletionForecaster {

    /** Below this much recent teaching time a pace is noise, so no forecast is made. */
    static final double MIN_WINDOW_WEEKS = 0.2;

    private CompletionForecaster() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    /**
     * @param weeksNeeded null when there is too little recent teaching time to measure a pace,
     *                    or when the pace is zero
     * @param forecastable false when the window is too short to say anything; status is then
     *                     ON_TRACK by convention (nothing to warn about yet)
     */
    public record Result(
            int remainingPeriods,
            double averagePeriodsPerWeek,
            Double weeksNeeded,
            double teachingWeeksRemaining,
            boolean forecastable,
            EProgressStatus status) {
    }

    /**
     * @param plannedPeriods       sum of the topics' planned periods in scope
     * @param completedPeriods     validated periods in scope, each topic capped at its plan
     * @param recentPeriods        validated periods taught inside the pace window
     * @param recentWeeks          teaching weeks inside the pace window
     * @param remainingWeeks       teaching weeks left before the deadline
     * @param atRiskMargin         fraction of the remaining weeks kept as a safety margin, e.g. 0.15
     */
    public static Result forecast(final int plannedPeriods, final int completedPeriods,
            final int recentPeriods, final double recentWeeks, final double remainingWeeks,
            final double atRiskMargin) {

        final int remaining = Math.max(0, plannedPeriods - completedPeriods);
        final double pace = recentWeeks > 0 ? recentPeriods / recentWeeks : 0;

        if (remaining == 0) {
            return new Result(0, pace, 0.0, remainingWeeks, true, EProgressStatus.ON_TRACK);
        }
        if (recentWeeks < MIN_WINDOW_WEEKS) {
            return new Result(remaining, pace, null, remainingWeeks, false, EProgressStatus.ON_TRACK);
        }
        if (pace <= 0) {
            // Work left and nothing validated recently: no pace can finish it.
            return new Result(remaining, 0, null, remainingWeeks, true, EProgressStatus.BEHIND);
        }

        final double weeksNeeded = remaining / pace;
        final EProgressStatus status;
        if (weeksNeeded > remainingWeeks) {
            status = EProgressStatus.BEHIND;
        } else if (weeksNeeded > remainingWeeks * (1 - atRiskMargin)) {
            status = EProgressStatus.AT_RISK;
        } else {
            status = EProgressStatus.ON_TRACK;
        }
        return new Result(remaining, pace, weeksNeeded, remainingWeeks, true, status);
    }

    /** Completion % of proposal section 9.1, rounded half-up to a whole percent. */
    public static int percent(final int completed, final int planned) {
        if (planned <= 0) {
            return 0;
        }
        return (int) Math.round(Math.min(completed, planned) * 100.0 / planned);
    }
}
