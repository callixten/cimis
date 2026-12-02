package rw.cimis.analytics.dto;

import java.time.LocalDate;
import java.util.UUID;

import rw.cimis.academic.domain.ELevelBand;
import rw.cimis.progress.domain.ETopicStatus;

/**
 * A topic still to finish, placed in the week the syllabus plan says it should start (the sum of
 * the planned periods before it, divided by periods per week).
 */
public record ScheduleItemDto(
        UUID assignmentId,
        UUID topicId,
        String topicTitle,
        String subjectName,
        String gradeName,
        String classGroupName,
        ELevelBand levelBand,
        int teachingWeek,
        LocalDate plannedStart,
        Long daysUntil,
        ETopicStatus topicStatus) {
}
