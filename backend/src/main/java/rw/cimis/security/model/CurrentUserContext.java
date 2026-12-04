package rw.cimis.security.model;

import java.util.UUID;

import rw.cimis.security.domain.EUserRole;

/**
 * The authenticated caller, as established by the JWT filter for the current request.
 *
 * <p>The scope ids come from the token, which was signed from the {@code app_user} row at
 * sign-in. Services bound every query with them through {@code OrgScopeService} - never with an
 * id the caller passes as a query parameter.
 *
 * <p>The one exception is a System Administrator <i>viewing as</i> a level (see
 * {@code ViewAsService}): the filter then replaces {@code role} and the scope ids with those of
 * the chosen district, sector or school, and keeps the real role in {@code realRole}. The
 * {@code userId} is always the real person's, so reviews and the audit trail name who acted.
 */
public record CurrentUserContext(
        UUID userId,
        String username,
        EUserRole role,
        UUID districtId,
        UUID sectorId,
        UUID schoolId,
        EUserRole realRole,
        String viewAsLabel) {

    /** A caller acting as themselves. */
    public CurrentUserContext(final UUID userId, final String username, final EUserRole role,
            final UUID districtId, final UUID sectorId, final UUID schoolId) {
        this(userId, username, role, districtId, sectorId, schoolId, null, null);
    }

    public boolean is(final EUserRole candidate) {
        return role == candidate;
    }

    /** True while a System Administrator is acting with another level's role and scope. */
    public boolean viewingAs() {
        return realRole != null;
    }

    /** This caller acting with another role and scope; the user id stays the same. */
    public CurrentUserContext actingAs(final EUserRole effectiveRole, final UUID effectiveDistrictId,
            final UUID effectiveSectorId, final UUID effectiveSchoolId, final String label) {
        return new CurrentUserContext(userId, username, effectiveRole, effectiveDistrictId, effectiveSectorId,
                effectiveSchoolId, role, label);
    }

    /** The school a school-level caller belongs to, failing loudly if a scoped user has none. */
    public UUID requireSchoolId() {
        if (schoolId == null) {
            throw new IllegalStateException("No school is bound to user " + username);
        }
        return schoolId;
    }
}
