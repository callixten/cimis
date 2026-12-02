package rw.cimis.teaching.domain;

/**
 * Only VALIDATED records count towards progress. SUBMITTED waits for the Head Teacher / DOS.
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum ETeachingRecordStatus {

    SUBMITTED("Awaiting validation"),
    VALIDATED("Validated"),
    REJECTED("Rejected");

    private final String label;

    ETeachingRecordStatus(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
