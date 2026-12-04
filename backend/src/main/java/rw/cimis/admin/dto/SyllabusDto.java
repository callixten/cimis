package rw.cimis.admin.dto;

import java.util.UUID;

public record SyllabusDto(UUID id, UUID curriculumVersionId, UUID gradeId, String gradeName, UUID subjectId,
        String subjectName, Short periodsPerWeek, boolean active) {
}
