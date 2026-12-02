package rw.cimis.document.domain;

/**
 * Pedagogical document kinds (My Documents filters).
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum EDocumentType {

    LESSON_PLAN("Lesson Plan"),
    UNIT_PLAN("Unit Plan"),
    SCHEME_OF_WORK("Scheme of Work"),
    ASSESSMENT("Assessment"),
    TEACHING_NOTES("Teaching Notes");

    private final String label;

    EDocumentType(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
