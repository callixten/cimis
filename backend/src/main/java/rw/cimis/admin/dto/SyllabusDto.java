package rw.cimis.admin.dto;

import java.util.UUID;

/** {@code combinationId} null: common to every class of the grade. */
public record SyllabusDto(UUID id, UUID curriculumVersionId, UUID gradeId, String gradeName, UUID subjectId,
        String subjectName, Short periodsPerWeek, UUID combinationId, String combinationCode, boolean active) {
}
