package rw.cimis.admin.dto;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SyllabusRequest(
        @NotNull(message = "Choose the curriculum version") UUID curriculumVersionId,
        @NotNull(message = "Choose the grade") UUID gradeId,
        @NotNull(message = "Choose the subject") UUID subjectId,
        @NotNull(message = "Enter the periods per week")
        @Min(value = 1, message = "Use 1 to 20 periods per week")
        @Max(value = 20, message = "Use 1 to 20 periods per week") Short periodsPerWeek,
        /* Optional: leave empty for a course common to every class of the grade. */
        UUID combinationId) {
}
