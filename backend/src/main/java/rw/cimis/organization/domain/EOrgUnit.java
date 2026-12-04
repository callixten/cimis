package rw.cimis.organization.domain;

/**
 * The organisation tables the admin panel manages, widest first.
 *
 * <p>Not {@code EOrgLevel}: that is the tier a user's access is scoped to, and nobody's access is
 * scoped to a province. Provinces exist for addresses and for narrowing pickers.
 */
public enum EOrgUnit {
    PROVINCE,
    DISTRICT,
    SECTOR,
    SCHOOL
}
