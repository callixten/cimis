package rw.cimis.admin.dto;

import java.time.LocalDate;
import java.util.UUID;

import rw.cimis.curriculum.domain.ECurriculumStatus;

public record CurriculumVersionDto(UUID id, String code, String name, LocalDate effectiveFrom,
        ECurriculumStatus status, boolean active) {
}
