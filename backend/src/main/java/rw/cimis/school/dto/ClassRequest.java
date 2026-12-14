package rw.cimis.school.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * A class (stream) of the caller's school, e.g. "P5 A" or "S5 MPC". {@code combinationId} is
 * required for an A-Level or TVET grade (one the school offers) and must be empty otherwise.
 * {@code academicYearId} is optional: a new class goes into the year selected in the header's
 * year switch, and an edited class stays in its year.
 */
public record ClassRequest(
        UUID academicYearId,
        @NotNull(message = "Choose the grade") UUID gradeId,
        @NotBlank(message = "Enter the class name") @Size(max = 40, message = "Use at most 40 characters") String name,
        UUID combinationId) {
}
