package rw.cimis.document.domain;

/**
 * Draft documents are editable; final ones are what gets printed and inspected.
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum EDocumentStatus {

    DRAFT("Draft"),
    FINAL("Final");

    private final String label;

    EDocumentStatus(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
