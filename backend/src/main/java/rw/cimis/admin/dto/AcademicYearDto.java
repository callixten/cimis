package rw.cimis.admin.dto;

import java.time.LocalDate;
import java.util.UUID;

import rw.cimis.academic.domain.EYearStatus;

/** {@code status}: PLANNED (being prepared), CURRENT (the open year) or CLOSED (an earlier year). */
public record AcademicYearDto(UUID id, String name, LocalDate startDate, LocalDate endDate, EYearStatus status,
        boolean active) {
}
