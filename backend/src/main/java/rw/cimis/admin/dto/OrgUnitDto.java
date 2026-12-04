package rw.cimis.admin.dto;

import java.util.UUID;

/**
 * A province, district, sector or school, with its address: the units above it. A level's own
 * slot and those below it are null - a district has a province only, a school all three.
 */
public record OrgUnitDto(
        UUID id,
        String code,
        String name,
        UUID provinceId,
        String provinceName,
        UUID districtId,
        String districtName,
        UUID sectorId,
        String sectorName,
        boolean active) {
}
