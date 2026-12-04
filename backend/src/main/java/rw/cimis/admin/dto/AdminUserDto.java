package rw.cimis.admin.dto;

import java.time.Instant;
import java.util.UUID;

import rw.cimis.security.domain.EUserRole;

/** An account as the administrator sees it, with the names of its scope. */
public record AdminUserDto(
        UUID id,
        String username,
        String fullName,
        String email,
        String phone,
        EUserRole role,
        String roleLabel,
        boolean active,
        boolean mustChangePassword,
        boolean locked,
        Instant lastLoginAt,
        UUID districtId,
        String districtName,
        UUID sectorId,
        String sectorName,
        UUID schoolId,
        String schoolName) {
}
