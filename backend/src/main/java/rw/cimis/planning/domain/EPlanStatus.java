package rw.cimis.planning.domain;

/**
 * A scheme of work is a DRAFT until the teacher finalises it.
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum EPlanStatus {

    DRAFT("Draft"),
    FINAL("Final");

    private final String label;

    EPlanStatus(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
