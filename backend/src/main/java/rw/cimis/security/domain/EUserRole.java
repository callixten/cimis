package rw.cimis.security.domain;

/**
 * The six CIMIS roles (proposal section 10). Each role also fixes which organisational scope
 * column on {@code app_user} must be filled - the {@code ck_app_user_scope} CHECK enforces the
 * same rule in the database.
 *
 * <p>Stored as {@code varchar} + CHECK, mapped {@code EnumType.STRING}. Adding a constant needs a
 * migration that recreates {@code ck_app_user_role}.
 */
public enum EUserRole {

    /** System configuration, accounts and curriculum data. No organisational scope. */
    SYSTEM_ADMIN("System Administrator", EOrgLevel.NATIONAL),
    /** National dashboards and reports. */
    NATIONAL_ADMIN("National Administrator", EOrgLevel.NATIONAL),
    /** One district. */
    DISTRICT_ADMIN("District Administrator", EOrgLevel.DISTRICT),
    /** One sector and its schools. */
    SECTOR_ADMIN("Sector Administrator", EOrgLevel.SECTOR),
    /** Head Teacher or Director of Studies: one school, validates teaching records. */
    HEAD_TEACHER("Head Teacher / DOS", EOrgLevel.SCHOOL),
    /** Own assignments, plans and teaching records. */
    TEACHER("Teacher", EOrgLevel.SCHOOL);

    private final String description;
    private final EOrgLevel scopeLevel;

    EUserRole(final String description, final EOrgLevel scopeLevel) {
        this.description = description;
        this.scopeLevel = scopeLevel;
    }

    public String getDescription() {
        return description;
    }

    public EOrgLevel getScopeLevel() {
        return scopeLevel;
    }
}
