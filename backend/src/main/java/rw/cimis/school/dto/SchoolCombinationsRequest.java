package rw.cimis.school.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** The full set of combinations the school offers; anything not listed is dropped. */
public record SchoolCombinationsRequest(
        @NotNull(message = "Send the list of combinations, which may be empty")
        @Size(max = 200, message = "Too many combinations in one request") List<@NotNull UUID> combinationIds) {
}
