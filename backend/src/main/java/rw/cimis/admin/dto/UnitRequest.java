package rw.cimis.admin.dto;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UnitRequest(
        @NotNull(message = "Choose the syllabus") UUID syllabusId,
        @NotNull(message = "Enter the unit number") @Min(1) @Max(99) Short unitNo,
        @NotBlank(message = "Enter a title") @Size(max = 200) String title,
        @Size(max = 500) String keyCompetence) {
}
