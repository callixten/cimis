package rw.cimis.admin.dto;

import java.util.UUID;

public record SubjectDto(UUID id, String code, String name, boolean active) {
}
