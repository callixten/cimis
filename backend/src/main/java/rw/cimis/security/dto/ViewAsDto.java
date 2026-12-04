package rw.cimis.security.dto;

import java.util.UUID;

import rw.cimis.security.domain.EOrgLevel;
import rw.cimis.security.domain.EUserRole;
import rw.cimis.security.model.ViewAsScope;

/** The level a System Administrator is currently viewing as, for the header and the menu. */
public record ViewAsDto(
        EOrgLevel level,
        UUID orgId,
        String orgName,
        EUserRole effectiveRole,
        String effectiveRoleLabel) {

    public static ViewAsDto from(final ViewAsScope scope) {
        return new ViewAsDto(scope.level(), scope.orgId(), scope.orgName(), scope.role(),
                scope.role().getDescription());
    }
}
