package rw.cimis.admin.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AcademicYearRequest(
        @NotBlank(message = "Enter a name, e.g. 2026/2027") @Size(max = 20) String name,
        @NotNull(message = "Choose the first day") LocalDate startDate,
        @NotNull(message = "Choose the last day") LocalDate endDate) {
}
