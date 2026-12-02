package rw.cimis.teaching.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The teacher reads this reason, so it must say what to fix. */
public record RejectTeachingRecordRequest(@NotBlank @Size(max = 500) String reason) {
}
