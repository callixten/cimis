package rw.cimis.admin.dto;

import java.util.UUID;

public record PathwayDto(UUID id, String code, String name, UUID levelId, String levelName, Short sortOrder,
        long combinations, boolean active) {
}
