package rw.cimis.admin.dto;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rw.cimis.security.domain.EUserRole;

/**
 * A new account. Which scope id is required follows from the role (see {@code ck_app_user_scope});
 * the others are ignored. The account must replace the temporary password at first sign-in.
 */
public record CreateUserRequest(
        @NotBlank(message = "Enter a username")
        @Pattern(regexp = "[a-zA-Z0-9._-]{3,64}",
                message = "Use 3 to 64 letters, digits, dots, dashes or underscores") String username,
        @NotBlank(message = "Enter the full name") @Size(max = 150) String fullName,
        @Email(message = "Enter a valid email address") @Size(max = 150) String email,
        @Size(max = 20, message = "Use at most 20 characters") String phone,
        @NotNull(message = "Choose a role") EUserRole role,
        UUID districtId,
        UUID sectorId,
        UUID schoolId,
        @NotBlank(message = "Enter a temporary password")
        @Size(min = 8, max = 128, message = "Use 8 to 128 characters") String temporaryPassword) {
}
