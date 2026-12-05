package rw.cimis.admin.dto;

import java.util.UUID;

import rw.cimis.academic.domain.ELevelBand;

public record GradeDto(UUID id, String code, String name, UUID levelId, String levelName, ELevelBand levelBand,
        Short sortOrder, boolean active) {
}
