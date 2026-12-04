package rw.cimis.admin.dto;

import java.time.Instant;
import java.util.UUID;

public record AuditRecordDto(
        UUID id,
        Instant occurredAt,
        UUID actorUserId,
        String actorUsername,
        String actorName,
        String action,
        String entityType,
        UUID entityId,
        String detail) {
}
