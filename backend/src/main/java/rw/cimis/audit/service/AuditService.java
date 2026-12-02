package rw.cimis.audit.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.audit.domain.AuditRecord;
import rw.cimis.audit.repository.AuditRecordRepository;

/**
 * Writes the audit trail. Joins the caller's transaction ({@code MANDATORY}), so an audit line
 * exists exactly when the change it describes was committed.
 */
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditRecordRepository auditRecordRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(final UUID actorUserId, final String action, final String entityType,
            final UUID entityId, final String detail) {
        final AuditRecord row = new AuditRecord();
        row.setOccurredAt(OffsetDateTime.now(ZoneOffset.UTC));
        row.setActorUserId(actorUserId);
        row.setAction(action);
        row.setEntityType(entityType);
        row.setEntityId(entityId);
        row.setDetail(detail);
        auditRecordRepository.save(row);
    }
}
