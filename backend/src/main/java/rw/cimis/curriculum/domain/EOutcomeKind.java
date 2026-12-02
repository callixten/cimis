package rw.cimis.curriculum.domain;

/**
 * The three outcome families of the competence-based curriculum.
 *
 * <p>Stored as varchar + CHECK; adding a constant needs a migration that recreates the CHECK.
 */
public enum EOutcomeKind {

    KNOWLEDGE("Knowledge and understanding"),
    SKILL("Skills"),
    ATTITUDE("Attitudes and values");

    private final String label;

    EOutcomeKind(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
