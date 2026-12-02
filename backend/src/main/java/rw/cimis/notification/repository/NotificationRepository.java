package rw.cimis.notification.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.notification.domain.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    @Query("""
            SELECT n FROM Notification n
            WHERE n.recipientUserId = :userId AND n.state = rw.cimis.common.domain.EEntityState.ACTIVE
            ORDER BY n.createdAt DESC
            """)
    Page<Notification> findForRecipient(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
            SELECT COUNT(n) FROM Notification n
            WHERE n.recipientUserId = :userId AND n.readAt IS NULL
              AND n.state = rw.cimis.common.domain.EEntityState.ACTIVE
            """)
    long countUnread(@Param("userId") UUID userId);

    Optional<Notification> findByIdAndRecipientUserId(UUID id, UUID recipientUserId);
}
