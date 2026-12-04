package rw.cimis.admin.dto;

import rw.cimis.security.domain.EOrgLevel;
import rw.cimis.security.domain.EUserRole;

/** A fixed role: what it is for, which scope it needs, and how many active accounts hold it. */
public record RoleDto(
        EUserRole role,
        String label,
        EOrgLevel scopeLevel,
        String responsibilities,
        long activeUsers) {
}
