package rw.cimis.notification.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** An in-app alert for one user. */
@Entity
@Table(name = "notification")
@Getter
@Setter
public class Notification extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "recipient_user_id", nullable = false)
    private UUID recipientUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 24)
    private ESeverity severity;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "body", nullable = false, length = 1000)
    private String body;

    @Column(name = "link_path", length = 300)
    private String linkPath;

    @Column(name = "read_at")
    private OffsetDateTime readAt;
}
