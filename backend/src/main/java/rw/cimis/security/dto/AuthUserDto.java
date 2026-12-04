package rw.cimis.security.dto;

import java.util.UUID;

import rw.cimis.security.domain.EUserRole;

/**
 * Who is signed in, with the names of their scope for the header and greeting.
 *
 * @param viewAs set only while a System Administrator is viewing as another level
 */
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
        String schoolName,
        ViewAsDto viewAs) {

    public AuthUserDto withViewAs(final ViewAsDto value) {
        return new AuthUserDto(id, username, fullName, role, roleLabel, mustChangePassword, districtId,
                districtName, sectorId, sectorName, schoolId, schoolName, value);
    }
}
