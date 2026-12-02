package rw.cimis.document.repository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.document.domain.PedagogicalDocument;

@Repository
public interface PedagogicalDocumentRepository extends JpaRepository<PedagogicalDocument, UUID> {

    /** A teacher's documents, newest first; {@code docType} null means every type. */
    @Query(value = """
            SELECT d.id AS id, d.doc_type AS docType, d.title AS title, d.status AS status,
                   d.updated_at AS updatedAt, s.name AS subjectName, cg.name AS classGroupName
            FROM pedagogical_document d
            LEFT JOIN teaching_assignment ta ON ta.id = d.assignment_id
            LEFT JOIN class_group cg ON cg.id = ta.class_group_id
            LEFT JOIN syllabus sy ON sy.id = ta.syllabus_id
            LEFT JOIN subject s ON s.id = sy.subject_id
            WHERE d.owner_user_id = :ownerId AND d.state = 'ACTIVE'
              AND (CAST(:docType AS varchar) IS NULL OR d.doc_type = CAST(:docType AS varchar))
            ORDER BY d.updated_at DESC
            """, countQuery = """
            SELECT COUNT(*) FROM pedagogical_document d
            WHERE d.owner_user_id = :ownerId AND d.state = 'ACTIVE'
              AND (CAST(:docType AS varchar) IS NULL OR d.doc_type = CAST(:docType AS varchar))
            """, nativeQuery = true)
    Page<DocumentView> findForOwner(@Param("ownerId") UUID ownerId, @Param("docType") String docType,
            Pageable pageable);

    interface DocumentView {
        UUID getId();

        String getDocType();

        String getTitle();

        String getStatus();

        Instant getUpdatedAt();

        String getSubjectName();

        String getClassGroupName();
    }
}
