package rw.cimis.progress.domain;

/** Derived from validated periods against the plan; never stored. */
public enum ETopicStatus {
    COMPLETED("Completed"),
    IN_PROGRESS("In progress"),
    NOT_STARTED("Not started");

    private final String label;

    ETopicStatus(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static ETopicStatus of(final int completedPeriods, final int plannedPeriods) {
        if (completedPeriods >= plannedPeriods) {
            return COMPLETED;
        }
        return completedPeriods > 0 ? IN_PROGRESS : NOT_STARTED;
    }
}
