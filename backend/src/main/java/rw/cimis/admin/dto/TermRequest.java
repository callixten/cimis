package rw.cimis.admin.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TermRequest(
        @NotNull(message = "Choose the academic year") UUID academicYearId,
        @NotNull(message = "Choose the term number")
        @Min(value = 1, message = "The term number must be 1, 2 or 3")
        @Max(value = 3, message = "The term number must be 1, 2 or 3") Short termNo,
        @NotBlank(message = "Enter a name, e.g. Term 1") @Size(max = 40) String name,
        @NotNull(message = "Choose the first day") LocalDate startDate,
        @NotNull(message = "Choose the last day") LocalDate endDate) {
}
