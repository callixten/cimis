package rw.cimis.prediction.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.service.TeachingCalendar;
import rw.cimis.admin.service.SettingsService;
import rw.cimis.prediction.dto.ForecastDto;

/**
 * Turns progress figures into a dated forecast, using the term's teaching calendar. The rules
 * themselves are in {@link CompletionForecaster}.
 */
@Service
@RequiredArgsConstructor
public class PredictionService {

    /** The two knobs, editable at runtime; {@code app.progress.*} is the fallback. */
    private final SettingsService settings;

    /** First day of the pace window: {@code paceWindowWeeks} teaching weeks back, not before term start. */
    public LocalDate paceWindowStart(final TeachingCalendar calendar, final LocalDate today) {
        final LocalDate candidate = today.minusWeeks(settings.paceWindowWeeks()).plusDays(1);
        return candidate.isBefore(calendar.termStart()) ? calendar.termStart() : candidate;
    }

    public ForecastDto forecast(final TeachingCalendar calendar, final LocalDate today,
            final int plannedPeriods, final int completedPeriods, final int recentPeriods) {

        final double recentWeeks = calendar.teachingDays(paceWindowStart(calendar, today), today)
                / (double) TeachingCalendar.DAYS_PER_WEEK;
        final CompletionForecaster.Result result = CompletionForecaster.forecast(plannedPeriods,
                completedPeriods, recentPeriods, recentWeeks, calendar.remainingWeeks(today),
                settings.atRiskMargin());

        final LocalDate forecastDate;
        if (result.remainingPeriods() == 0) {
            forecastDate = today;
        } else if (result.weeksNeeded() == null) {
            forecastDate = null;
        } else {
            forecastDate = calendar.addTeachingDays(today,
                    (int) Math.ceil(result.weeksNeeded() * TeachingCalendar.DAYS_PER_WEEK));
        }

        return new ForecastDto(result.remainingPeriods(), round1(result.averagePeriodsPerWeek()),
                result.weeksNeeded() == null ? null : round1(result.weeksNeeded()),
                round1(result.teachingWeeksRemaining()), forecastDate, calendar.termEnd(),
                result.forecastable(), result.status(), result.status().getLabel());
    }

    static double round1(final double value) {
        return Math.round(value * 10) / 10.0;
    }
}
