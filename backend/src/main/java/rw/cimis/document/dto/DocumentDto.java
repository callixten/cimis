package rw.cimis.document.dto;

import java.time.Instant;
import java.util.UUID;

import rw.cimis.document.domain.EDocumentStatus;
import rw.cimis.document.domain.EDocumentType;

public record DocumentDto(
        UUID id,
        EDocumentType docType,
        String docTypeLabel,
        String title,
        EDocumentStatus status,
        Instant updatedAt,
        String subjectName,
        String classGroupName) {
}
