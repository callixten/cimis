package rw.cimis.admin.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rw.cimis.security.domain.EUserRole;

/**
 * One temporary password for every active account of one level (role), optionally narrowed to
 * a district, sector or school. {@code mustChange} (default true) makes each owner replace it at
 * their next sign-in.
 */
public record BulkResetPasswordRequest(
        @NotNull(message = "Choose the level") EUserRole role,
        UUID districtId,
        UUID sectorId,
        UUID schoolId,
        @NotBlank(message = "Enter a temporary password")
        @Size(min = 8, max = 128, message = "Use 8 to 128 characters") String temporaryPassword,
        Boolean mustChange) {

    public boolean mustChangeOrDefault() {
        return !Boolean.FALSE.equals(mustChange);
    }
}
