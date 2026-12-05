package rw.cimis.security.domain;

/** A school account's position. DOS shares the HEAD_TEACHER role; the position tells them apart. */
public enum EStaffPosition {
    HEAD_TEACHER("Head Teacher", EUserRole.HEAD_TEACHER),
    DOS("Director of Studies", EUserRole.HEAD_TEACHER),
    TEACHER("Teacher", EUserRole.TEACHER);

    private final String label;
    private final EUserRole role;

    EStaffPosition(final String label, final EUserRole role) {
        this.label = label;
        this.role = role;
    }

    public String getLabel() {
        return label;
    }

    public EUserRole getRole() {
        return role;
    }

    /** The position an account has when none was recorded: the one its role implies. */
    public static EStaffPosition defaultFor(final EUserRole role) {
        return switch (role) {
            case HEAD_TEACHER -> HEAD_TEACHER;
            case TEACHER -> TEACHER;
            default -> null;
        };
    }
}
