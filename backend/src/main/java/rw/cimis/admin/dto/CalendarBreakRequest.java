package rw.cimis.admin.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Days inside a term with no teaching. They are taken out of every teaching-day count. */
public record CalendarBreakRequest(
        @NotNull(message = "Choose the term") UUID termId,
        @NotBlank(message = "Enter a name, e.g. Mid-term break") @Size(max = 100) String name,
        @NotNull(message = "Choose the first day") LocalDate startDate,
        @NotNull(message = "Choose the last day") LocalDate endDate) {
}
