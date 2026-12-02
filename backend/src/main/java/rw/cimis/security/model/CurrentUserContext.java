package rw.cimis.security.model;

import java.util.UUID;

import rw.cimis.security.domain.EUserRole;

/**
 * The authenticated caller, as established by the JWT filter for the current request.
 *
 * <p>The scope ids come from the token, which was signed from the {@code app_user} row at
 * sign-in. Services bound every query with them through {@code OrgScopeService} - never with an
 * id the caller passes as a query parameter.
 */
public record CurrentUserContext(
        UUID userId,
        String username,
        EUserRole role,
        UUID districtId,
        UUID sectorId,
        UUID schoolId) {

    public boolean is(final EUserRole candidate) {
        return role == candidate;
    }

    /** The school a school-level caller belongs to, failing loudly if a scoped user has none. */
    public UUID requireSchoolId() {
        if (schoolId == null) {
            throw new IllegalStateException("No school is bound to user " + username);
        }
        return schoolId;
    }
}
