package rw.cimis.admin.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rw.cimis.curriculum.domain.ECurriculumStatus;

public record CurriculumVersionRequest(
        @NotBlank(message = "Enter a code, e.g. CBC-2015") @Size(max = 24) String code,
        @NotBlank(message = "Enter a name") @Size(max = 150) String name,
        @NotNull(message = "Choose the date it takes effect") LocalDate effectiveFrom,
        @NotNull(message = "Choose a status") ECurriculumStatus status) {
}
