package rw.cimis.admin.dto;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PathwayRequest(
        @NotBlank(message = "Enter a code, e.g. GEN") @Size(max = 16) String code,
        @NotBlank(message = "Enter a name, e.g. General Education") @Size(max = 100) String name,
        @NotNull(message = "Choose the level") UUID levelId,
        @NotNull(message = "Enter the display order") @Min(0) @Max(99) Short sortOrder) {
}
