package rw.cimis.admin.dto;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** {@code plannedPeriods} is the denominator of every completion figure for this topic. */
public record TopicRequest(
        @NotNull(message = "Choose the unit") UUID unitId,
        @NotNull(message = "Enter the topic number") @Min(1) @Max(99) Short topicNo,
        @NotBlank(message = "Enter a title") @Size(max = 200) String title,
        @NotNull(message = "Enter the planned periods")
        @Min(value = 1, message = "Plan at least one period")
        @Max(value = 200, message = "Plan at most 200 periods") Short plannedPeriods,
        @NotNull(message = "Choose the term")
        @Min(value = 1, message = "The term number must be 1, 2 or 3")
        @Max(value = 3, message = "The term number must be 1, 2 or 3") Short plannedTermNo) {
}
