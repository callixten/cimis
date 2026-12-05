package rw.cimis.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LevelRequest(
        @NotBlank(message = "Enter a code, e.g. A_LEVEL") @Size(max = 16)
        @Pattern(regexp = "[A-Za-z0-9_]+", message = "Use letters, digits and underscores only") String code,
        @NotBlank(message = "Enter a name, e.g. A-Level") @Size(max = 60) String name,
        @NotNull(message = "Enter the display order") @Min(0) @Max(99) Short sortOrder,
        @NotNull(message = "Say whether classes at this level follow a combination") Boolean hasCombinations) {
}
