package rw.cimis.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "Enter a temporary password")
        @Size(min = 8, max = 128, message = "Use 8 to 128 characters") String temporaryPassword) {
}
