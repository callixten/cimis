package rw.cimis.admin.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CombinationRequest(
        @NotNull(message = "Choose the pathway") UUID pathwayId,
        @NotBlank(message = "Enter a code, e.g. MPC") @Size(max = 16) String code,
        @NotBlank(message = "Enter a name, e.g. Mathematics, Physics, Computer Science") @Size(max = 150)
        String name) {
}
