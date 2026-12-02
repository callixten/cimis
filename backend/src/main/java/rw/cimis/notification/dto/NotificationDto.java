package rw.cimis.notification.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import rw.cimis.notification.domain.ESeverity;

public record NotificationDto(
        UUID id,
        ESeverity severity,
        String title,
        String body,
        String linkPath,
        OffsetDateTime createdAt,
        boolean read) {
}
