package rw.cimis.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * A password an administrator sets for one account. {@code mustChange} (default true) makes the
 * owner replace it at their next sign-in; false lets them keep using it.
 */
public record ResetPasswordRequest(
        @NotBlank(message = "Enter a temporary password")
        @Size(min = 8, max = 128, message = "Use 8 to 128 characters") String temporaryPassword,
        Boolean mustChange) {

    public boolean mustChangeOrDefault() {
        return !Boolean.FALSE.equals(mustChange);
    }
}
