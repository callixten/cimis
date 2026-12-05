package rw.cimis.school.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * A class (stream) of the caller's school, e.g. "P5 A" or "S5 MPC". {@code combinationId} is
 * required for an A-Level or TVET grade (one the school offers) and must be empty otherwise.
 */
public record ClassRequest(
        @NotNull(message = "Choose the academic year") UUID academicYearId,
        @NotNull(message = "Choose the grade") UUID gradeId,
        @NotBlank(message = "Enter the class name") @Size(max = 40, message = "Use at most 40 characters") String name,
        UUID combinationId) {
}
