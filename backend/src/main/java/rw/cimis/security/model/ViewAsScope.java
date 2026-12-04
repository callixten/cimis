package rw.cimis.security.model;

import java.io.Serializable;
import java.util.UUID;

import rw.cimis.security.domain.EOrgLevel;
import rw.cimis.security.domain.EUserRole;

/**
 * A resolved "view as" target: the level and unit a System Administrator chose, the role that
 * level maps to, and the full chain of scope ids (a school also carries its sector and district).
 *
 * @param orgId null for the national level
 */
public record ViewAsScope(
        EOrgLevel level,
        UUID orgId,
        String orgName,
        EUserRole role,
        UUID districtId,
        UUID sectorId,
        UUID schoolId) implements Serializable {

    /** "Head Teacher / DOS, GS Kacyiru" - used in the audit trail and the header banner. */
    public String label() {
        return role.getDescription() + ", " + orgName;
    }
}
