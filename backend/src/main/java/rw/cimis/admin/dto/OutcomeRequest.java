package rw.cimis.admin.dto;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rw.cimis.curriculum.domain.EOutcomeKind;

public record OutcomeRequest(
        @NotNull(message = "Choose the topic") UUID topicId,
        @NotNull(message = "Enter the order") @Min(1) @Max(99) Short seqNo,
        @NotNull(message = "Choose the kind") EOutcomeKind kind,
        @NotBlank(message = "Describe the outcome") @Size(max = 500) String description) {
}
