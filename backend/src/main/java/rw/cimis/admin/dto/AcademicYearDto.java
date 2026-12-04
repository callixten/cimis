package rw.cimis.admin.dto;

import java.time.LocalDate;
import java.util.UUID;

public record AcademicYearDto(UUID id, String name, LocalDate startDate, LocalDate endDate, boolean active) {
}
