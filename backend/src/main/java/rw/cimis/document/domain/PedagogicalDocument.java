package rw.cimis.document.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/** A generated or uploaded pedagogical document (DOCX/PDF in storage). */
@Entity
@Table(name = "pedagogical_document")
@Getter
@Setter
public class PedagogicalDocument extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "assignment_id")
    private UUID assignmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "doc_type", nullable = false, length = 24)
    private EDocumentType docType;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private EDocumentStatus status;

    @Column(name = "storage_key", length = 300)
    private String storageKey;
}
