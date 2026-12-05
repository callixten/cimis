package rw.cimis.school.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rw.cimis.security.domain.EStaffPosition;

public record UpdateStaffRequest(
        @NotBlank(message = "Enter the full name") @Size(max = 150) String fullName,
        @Email(message = "Enter a valid email address") @Size(max = 150) String email,
        @Size(max = 20, message = "Use at most 20 characters") String phone,
        @NotNull(message = "Choose the position") EStaffPosition position) {
}
