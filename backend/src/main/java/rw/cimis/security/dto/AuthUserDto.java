package rw.cimis.security.dto;

import java.util.UUID;

import rw.cimis.security.domain.EUserRole;

/** Who is signed in, with the names of their scope for the header and greeting. */
public record AuthUserDto(
        UUID id,
        String username,
        String fullName,
        EUserRole role,
        String roleLabel,
        boolean mustChangePassword,
        UUID districtId,
        String districtName,
        UUID sectorId,
        String sectorName,
        UUID schoolId,
        String schoolName) {
}
