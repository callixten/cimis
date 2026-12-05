package rw.cimis.admin.dto;

import java.util.UUID;

/** A level with how much depends on it: its grades, pathways and the schools offering it. */
public record LevelDto(UUID id, String code, String name, Short sortOrder, boolean hasCombinations, long grades,
        long pathways, long schools, boolean active) {
}
