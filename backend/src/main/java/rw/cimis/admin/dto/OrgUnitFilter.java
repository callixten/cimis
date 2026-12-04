package rw.cimis.admin.dto;

import java.util.UUID;

/**
 * Narrows an organisation list by any unit above it: schools by province, district or sector,
 * and so on. A filter at or below the listed level is ignored.
 */
public record OrgUnitFilter(String q, UUID provinceId, UUID districtId, UUID sectorId) {
}
