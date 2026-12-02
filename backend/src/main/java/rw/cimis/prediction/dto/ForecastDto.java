package rw.cimis.prediction.dto;

import java.time.LocalDate;

import rw.cimis.progress.domain.EProgressStatus;

/**
 * The forecast as shown to a user. Weeks are teaching weeks (five teaching days), rounded to one
 * decimal for display.
 */
public record ForecastDto(
        int remainingPeriods,
        double averagePeriodsPerWeek,
        Double weeksNeeded,
        double teachingWeeksRemaining,
        LocalDate forecastCompletionDate,
        LocalDate deadline,
        boolean forecastable,
        EProgressStatus status,
        String statusLabel) {
}
