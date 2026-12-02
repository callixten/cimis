package rw.cimis.curriculum.domain;

/**
 * Lifecycle of a curriculum version. Only PUBLISHED versions are taught.
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum ECurriculumStatus {

    DRAFT("Draft"),
    PUBLISHED("Published"),
    RETIRED("Retired");

    private final String label;

    ECurriculumStatus(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
