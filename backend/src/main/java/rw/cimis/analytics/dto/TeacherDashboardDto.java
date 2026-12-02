package rw.cimis.analytics.dto;

import java.time.LocalDate;
import java.util.List;

import rw.cimis.notification.dto.NotificationDto;
import rw.cimis.progress.domain.EProgressStatus;
import rw.cimis.progress.dto.AssignmentProgressDto;

/**
 * The teacher's welcome page.
 *
 * <p>Two different percentages, on purpose: {@code termElapsedPercent} is calendar time used
 * (teaching weeks elapsed / teaching weeks in term), {@code syllabusCoveragePercent} is teaching
 * done (validated periods / planned periods). Coverage below time elapsed is what "behind" looks
 * like.
 */
public record TeacherDashboardDto(
        String termName,
        String academicYearName,
        LocalDate termStart,
        LocalDate termEnd,
        int currentWeek,
        int totalWeeks,
        double weeksRemaining,
        int termElapsedPercent,
        int syllabusCoveragePercent,
        int plannedPeriods,
        int completedPeriods,
        int pendingPeriods,
        int topicsCompleted,
        int topicsInProgress,
        int topicsTotal,
        long unreadAlerts,
        EProgressStatus overallStatus,
        List<AssignmentProgressDto> assignments,
        List<NotificationDto> recentAlerts) {
}
