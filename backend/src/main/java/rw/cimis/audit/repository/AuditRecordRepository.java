package rw.cimis.audit.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.audit.domain.AuditRecord;

@Repository
public interface AuditRecordRepository extends JpaRepository<AuditRecord, UUID> {
}
