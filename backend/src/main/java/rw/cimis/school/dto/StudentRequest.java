package rw.cimis.school.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * A student of the caller's school. {@code classGroupId} places them in a class of
 * {@code academicYearId}; null leaves them unplaced for that year.
 */
public record StudentRequest(
        @NotBlank(message = "Enter the student code") @Size(max = 20, message = "Use at most 20 characters") String studentCode,
        @NotBlank(message = "Enter the full name") @Size(max = 150) String fullName,
        @NotNull(message = "Choose the sex") @Pattern(regexp = "[MF]", message = "Choose M or F") String sex,
        @Past(message = "The date of birth must be in the past") LocalDate dateOfBirth,
        @Size(max = 20, message = "Use at most 20 characters") String guardianPhone,
        @NotNull(message = "Choose the academic year") UUID academicYearId,
        UUID classGroupId) {
}
