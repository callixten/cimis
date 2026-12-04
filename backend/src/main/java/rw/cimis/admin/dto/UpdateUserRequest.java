package rw.cimis.admin.dto;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rw.cimis.security.domain.EUserRole;

/** Profile, role and scope. A change of role or scope signs the user out everywhere. */
public record UpdateUserRequest(
        @NotBlank(message = "Enter the full name") @Size(max = 150) String fullName,
        @Email(message = "Enter a valid email address") @Size(max = 150) String email,
        @Size(max = 20, message = "Use at most 20 characters") String phone,
        @NotNull(message = "Choose a role") EUserRole role,
        UUID districtId,
        UUID sectorId,
        UUID schoolId) {
}
