package rw.cimis.progress.dto;

import java.util.UUID;

import rw.cimis.academic.domain.ELevelBand;
import rw.cimis.prediction.dto.ForecastDto;

/** Term progress of one class-and-subject assignment, with its forecast. */
public record AssignmentProgressDto(
        UUID assignmentId,
        String classGroupName,
        String gradeCode,
        String gradeName,
        ELevelBand levelBand,
        UUID subjectId,
        String subjectName,
        int periodsPerWeek,
        int plannedPeriods,
        int completedPeriods,
        int pendingPeriods,
        int percent,
        int topicsCompleted,
        int topicsInProgress,
        int topicsTotal,
        double plannedWeeks,
        double weeksCovered,
        ForecastDto forecast) {
}
