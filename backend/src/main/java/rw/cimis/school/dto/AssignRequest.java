package rw.cimis.school.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

/** Allocate a course of a class to a teacher; hands over from any current teacher. */
public record AssignRequest(
        @NotNull(message = "Choose the class") UUID classGroupId,
        @NotNull(message = "Choose the course") UUID syllabusId,
        @NotNull(message = "Choose the teacher") UUID teacherUserId) {
}
