package rw.cimis.school.dto;

import java.time.LocalDate;
import java.util.UUID;

/** A student and, for the year asked about, their class (null when not placed yet). */
public record StudentDto(UUID id, String studentCode, String fullName, String sex, LocalDate dateOfBirth,
        String guardianPhone, UUID classGroupId, String classGroupName, boolean active) {
}
