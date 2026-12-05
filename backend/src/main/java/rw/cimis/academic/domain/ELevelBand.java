package rw.cimis.academic.domain;

/**
 * Level bands used by the tracker filters. Each names the built-in level it belongs to, so a
 * grade's band can be checked against its level ({@link #levelCode()}).
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum ELevelBand {

    NURSERY("Nursery", "NURSERY"),
    P1_P3("P1–P3", "PRIMARY"),
    P4_P6("P4–P6", "PRIMARY"),
    S1_S3("S1–S3", "O_LEVEL"),
    S4_S6("S4–S6", "A_LEVEL"),
    TVET("TVET", "TVET");

    private final String label;
    private final String levelCode;

    ELevelBand(final String label, final String levelCode) {
        this.label = label;
        this.levelCode = levelCode;
    }

    public String getLabel() {
        return label;
    }

    /** The code of the built-in education level this band belongs to. */
    public String levelCode() {
        return levelCode;
    }
}
