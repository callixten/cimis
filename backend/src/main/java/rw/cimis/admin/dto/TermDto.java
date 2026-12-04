package rw.cimis.admin.dto;

import java.time.LocalDate;
import java.util.UUID;

public record TermDto(UUID id, UUID academicYearId, Short termNo, String name, LocalDate startDate,
        LocalDate endDate, boolean active) {
}
