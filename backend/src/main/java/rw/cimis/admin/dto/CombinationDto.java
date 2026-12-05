package rw.cimis.admin.dto;

import java.util.UUID;

public record CombinationDto(UUID id, UUID pathwayId, String pathwayName, UUID levelId, String levelName,
        String code, String name, boolean active) {
}
