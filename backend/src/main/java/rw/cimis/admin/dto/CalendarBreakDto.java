package rw.cimis.admin.dto;

import java.time.LocalDate;
import java.util.UUID;

public record CalendarBreakDto(UUID id, UUID termId, String name, LocalDate startDate, LocalDate endDate,
        boolean active) {
}
