package rw.cimis.common.domain;

/**
 * Archive flag on {@link BaseEntity}. It means "hidden from pickers", nothing more.
 *
 * <p>Deliberately NOT a business lifecycle: tables carry their own {@code status} column
 * ({@code teaching_record.status}, {@code curriculum_version.status}, ...) and that is what
 * screens and progress figures filter on. Never expose this enum in a DTO.
 */
public enum EEntityState {

    ACTIVE("Active"),
    INACTIVE("Archived");

    private final String description;

    EEntityState(final String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
