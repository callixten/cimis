package rw.cimis.audit.repository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.audit.domain.AuditRecord;

@Repository
public interface AuditRecordRepository extends JpaRepository<AuditRecord, UUID> {

    /**
     * The audit trail, newest first, with the actor's name. Text filters use '' for "any"; the
     * time window is always bound (the service widens it when no dates are given).
     */
    String SEARCH_FROM = """
            FROM audit_record a
            LEFT JOIN app_user u ON u.id = a.actor_user_id
            WHERE (:actor = '' OR lower(u.username) LIKE :actor OR lower(u.full_name) LIKE :actor)
              AND (:action = '' OR a.action LIKE :action)
              AND (:entityType = '' OR a.entity_type = :entityType)
              AND a.occurred_at >= :fromInstant AND a.occurred_at < :toInstant
            """;

    @Query(value = """
            SELECT a.id AS id, a.occurred_at AS occurredAt, a.actor_user_id AS actorUserId,
                   u.username AS actorUsername, u.full_name AS actorName, a.action AS action,
                   a.entity_type AS entityType, a.entity_id AS entityId, a.detail AS detail
            """ + SEARCH_FROM + " ORDER BY a.occurred_at DESC, a.id",
            countQuery = "SELECT count(*) " + SEARCH_FROM,
            nativeQuery = true)
    Page<AuditView> search(@Param("actor") String actor, @Param("action") String action,
            @Param("entityType") String entityType, @Param("fromInstant") Instant from,
            @Param("toInstant") Instant to, Pageable pageable);

    interface AuditView {
        UUID getId();

        Instant getOccurredAt();

        UUID getActorUserId();

        String getActorUsername();

        String getActorName();

        String getAction();

        String getEntityType();

        UUID getEntityId();

        String getDetail();
    }
}
