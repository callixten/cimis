package rw.cimis.admin.dto;

import java.util.UUID;

public record UnitDto(UUID id, UUID syllabusId, Short unitNo, String title, String keyCompetence, boolean active) {
}
