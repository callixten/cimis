package rw.cimis.notification.domain;

/**
 * Alert severity, matching the mockup badges.
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum ESeverity {

    URGENT("Urgent"),
    WARNING("Warning"),
    INFO("Info"),
    SUCCESS("Success");

    private final String label;

    ESeverity(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
