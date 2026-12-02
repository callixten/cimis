package rw.cimis.audit.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * One line of the audit trail. Append-only, so deliberately not a {@code BaseEntity}: it has no
 * version, no archive flag and no update stamps - nothing about it ever changes.
 */
@Entity
@Table(name = "audit_record")
@Getter
@Setter
public class AuditRecord {

    @Id
    @UuidGenerator
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private OffsetDateTime occurredAt;

    @Column(name = "actor_user_id", updatable = false)
    private UUID actorUserId;

    @Column(name = "action", nullable = false, length = 48, updatable = false)
    private String action;

    @Column(name = "entity_type", nullable = false, length = 48, updatable = false)
    private String entityType;

    @Column(name = "entity_id", updatable = false)
    private UUID entityId;

    @Column(name = "detail", length = 1000, updatable = false)
    private String detail;
}
