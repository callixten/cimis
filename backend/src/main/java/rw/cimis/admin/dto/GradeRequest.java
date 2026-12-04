package rw.cimis.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rw.cimis.academic.domain.ELevelBand;

public record GradeRequest(
        @NotBlank(message = "Enter a code, e.g. P5") @Size(max = 8) String code,
        @NotBlank(message = "Enter a name, e.g. Primary 5") @Size(max = 40) String name,
        @NotNull(message = "Choose the level band") ELevelBand levelBand,
        @NotNull(message = "Enter the display order") @Min(0) @Max(99) Short sortOrder) {
}
