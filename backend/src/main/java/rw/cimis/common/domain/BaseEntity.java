package rw.cimis.common.domain;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

/**
 * Shared identity, optimistic lock, archive flag and audit stamps.
 *
 * <ul>
 *   <li>{@code state} is mapped {@link EnumType#STRING}, never ORDINAL - an ordinal stores
 *       position, so reordering a constant silently rewrites every historical row.
 *   <li>Columns are lowercase snake_case, matching the migration.
 *   <li>{@code created_by}/{@code updated_by} carry no FK to {@code app_user} on purpose: the
 *       reference must survive a user being removed.
 * </ul>
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @UuidGenerator
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false, length = 24)
    private EEntityState state = EEntityState.ACTIVE;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private UUID createdBy;

    @LastModifiedBy
    @Column(name = "updated_by")
    private UUID updatedBy;

    public boolean isActive() {
        return EEntityState.ACTIVE.equals(state);
    }

    /** Marks this row dirty so Hibernate bumps {@code @Version} even when no business field changed. */
    public void touch() {
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * Identity by primary key, and only once persisted. Two unsaved entities are equal only
     * if they are the same object, which keeps them usable in a {@code HashSet} before the
     * id is assigned.
     */
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof BaseEntity that)) {
            return false;
        }
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return id != null ? Objects.hash(id) : System.identityHashCode(this);
    }
}
