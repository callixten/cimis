package rw.cimis.school.dto;

import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import rw.cimis.organization.domain.ESchoolOwnership;

/** What a Head Teacher may change. Code and location stay with the administrator. */
public record SchoolProfileRequest(
        @NotBlank(message = "Enter the school name") @Size(max = 150, message = "Use at most 150 characters") String name,
        @Size(max = 20, message = "Use at most 20 characters") String phone,
        @Email(message = "Enter a valid email address") @Size(max = 150) String email,
        @Size(max = 40, message = "Use at most 40 characters") String poBox,
        @Size(max = 200, message = "Use at most 200 characters") String motto,
        ESchoolOwnership ownership,
        /* The education levels the school offers; null is treated as none. */
        @Size(max = 20, message = "Too many levels") Set<UUID> levelIds) {
}
