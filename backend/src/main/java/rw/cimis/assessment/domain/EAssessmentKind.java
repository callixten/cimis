package rw.cimis.assessment.domain;

/**
 * Assessment types on the Assessment Planner.
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum EAssessmentKind {

    FORMATIVE("Formative"),
    MID_TERM("Mid-term"),
    PRACTICAL("Practical"),
    END_OF_TERM("End of term");

    private final String label;

    EAssessmentKind(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
