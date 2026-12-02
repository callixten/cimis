package rw.cimis.academic.domain;

/**
 * Primary and secondary level bands used by the tracker filters.
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum ELevelBand {

    P1_P3("P1–P3"),
    P4_P6("P4–P6"),
    S1_S3("S1–S3"),
    S4_S6("S4–S6");

    private final String label;

    ELevelBand(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
