package rw.cimis.progress.dto;

import java.util.UUID;

import rw.cimis.progress.domain.ETopicStatus;

/**
 * One topic's progress. Periods are the unit of record; weeks are derived from the syllabus's
 * periods per week for display ("Weeks covered 1/3").
 */
public record TopicProgressDto(
        UUID topicId,
        int unitNo,
        String unitTitle,
        int topicNo,
        String title,
        int plannedPeriods,
        int completedPeriods,
        int pendingPeriods,
        double plannedWeeks,
        double weeksCovered,
        int percent,
        ETopicStatus status) {
}
