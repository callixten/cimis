package rw.cimis.progress.domain;

/**
 * Rule-based forecast outcome (proposal section 9.2).
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum EProgressStatus {

    ON_TRACK("On Track"),
    AT_RISK("At Risk"),
    BEHIND("Behind Schedule");

    private final String label;

    EProgressStatus(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
