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
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.model.CurrentUserHolder;

/**
 * Writes the audit trail. Joins the caller's transaction ({@code MANDATORY}), so an audit line
 * exists exactly when the change it describes was committed.
 */
@Service
@RequiredArgsConstructor
public class AuditService {

    private static final int MAX_DETAIL = 1000;

    private final AuditRecordRepository auditRecordRepository;

    /**
     * When a System Administrator acts while viewing as a level, the line still names the real
     * administrator and says which level they were acting as.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(final UUID actorUserId, final String action, final String entityType,
            final UUID entityId, final String detail) {
        final AuditRecord row = new AuditRecord();
        row.setOccurredAt(OffsetDateTime.now(ZoneOffset.UTC));
        row.setActorUserId(actorUserId);
        row.setAction(action);
        row.setEntityType(entityType);
        row.setEntityId(entityId);
        row.setDetail(withViewAs(detail));
        auditRecordRepository.save(row);
    }

    private static String withViewAs(final String detail) {
        final CurrentUserContext caller = CurrentUserHolder.get();
        if (caller == null || !caller.viewingAs()) {
            return detail;
        }
        final String note = "[as " + caller.viewAsLabel() + "]";
        final String full = detail == null || detail.isBlank() ? note : detail + " " + note;
        return full.length() <= MAX_DETAIL ? full : full.substring(0, MAX_DETAIL);
    }
}
