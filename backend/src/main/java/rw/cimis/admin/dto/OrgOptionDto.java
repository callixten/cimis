package rw.cimis.admin.dto;

import java.util.UUID;

/** An entry in a district, sector or school picker. */
public record OrgOptionDto(UUID id, String code, String name) {
}
