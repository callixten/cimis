package rw.cimis.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubjectRequest(
        @NotBlank(message = "Enter a code, e.g. MATH") @Size(max = 16) String code,
        @NotBlank(message = "Enter a name") @Size(max = 100) String name) {
}
