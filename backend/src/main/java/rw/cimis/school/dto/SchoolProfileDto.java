package rw.cimis.school.dto;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import rw.cimis.organization.domain.ESchoolOwnership;

/** The school as its Head Teacher sees it. Code and address are the administrator's, shown read-only. */
public record SchoolProfileDto(UUID id, String code, String name, String provinceName, String districtName,
        String sectorName, String phone, String email, String poBox, String motto, ESchoolOwnership ownership,
        Set<UUID> levelIds, List<String> levels, boolean hasLogo, List<LeaderDto> leaders) {

    /** A Head Teacher or DOS of the school, from the accounts. */
    public record LeaderDto(UUID id, String position, String positionLabel, String fullName, String phone,
            String email) {
    }
}
