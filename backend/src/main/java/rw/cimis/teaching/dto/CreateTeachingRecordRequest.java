package rw.cimis.teaching.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** A lesson the teacher says they taught. The teacher is the caller, never a field here. */
public record CreateTeachingRecordRequest(
        @NotNull UUID assignmentId,
        @NotNull UUID topicId,
        @NotNull LocalDate taughtOn,
        @NotNull @Min(1) @Max(10) Integer periods,
        @NotBlank @Size(max = 1000) String contentCovered,
        @Size(max = 1000) String remarks) {
}
