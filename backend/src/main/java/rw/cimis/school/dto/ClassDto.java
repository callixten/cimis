package rw.cimis.school.dto;

import java.util.UUID;

public record ClassDto(UUID id, String name, UUID academicYearId, UUID gradeId, String gradeCode, String gradeName,
        UUID levelId, String levelName, UUID combinationId, String combinationCode, String combinationName,
        long students, long assignments, boolean active) {
}
