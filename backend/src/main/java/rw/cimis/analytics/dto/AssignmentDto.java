package rw.cimis.analytics.dto;

import java.util.UUID;

import rw.cimis.academic.domain.ELevelBand;

/** A class-and-subject the teacher teaches; feeds the pickers and tracker tabs. */
public record AssignmentDto(
        UUID assignmentId,
        String classGroupName,
        String gradeCode,
        String gradeName,
        ELevelBand levelBand,
        UUID subjectId,
        String subjectName,
        int periodsPerWeek) {
}
