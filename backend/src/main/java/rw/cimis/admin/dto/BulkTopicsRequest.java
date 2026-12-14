package rw.cimis.admin.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Several lessons (topics) for one unit at once, all in the same term. They are numbered after
 * the unit's last lesson, in the order given.
 */
public record BulkTopicsRequest(
        @NotNull(message = "Choose the term")
        @Min(value = 1, message = "The term number must be 1, 2 or 3")
        @Max(value = 3, message = "The term number must be 1, 2 or 3") Short plannedTermNo,
        @NotEmpty(message = "Enter at least one lesson")
        @Size(max = 50, message = "Add at most 50 lessons at a time") List<@Valid Lesson> lessons) {

    public record Lesson(
            @NotBlank(message = "Every lesson needs a title") @Size(max = 200, message = "Use at most 200 characters for a title") String title,
            @NotNull(message = "Enter the planned periods")
            @Min(value = 1, message = "Plan at least one period")
            @Max(value = 200, message = "Plan at most 200 periods") Short plannedPeriods) {
    }
}
