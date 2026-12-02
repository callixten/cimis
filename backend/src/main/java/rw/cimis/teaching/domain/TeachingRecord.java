package rw.cimis.teaching.domain;

import java.time.LocalDate;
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

/** Evidence of a lesson actually taught. Append-only: reviewed once, never edited or deleted. */
@Entity
@Table(name = "teaching_record")
@Getter
@Setter
public class TeachingRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "assignment_id", nullable = false)
    private UUID assignmentId;

    @Column(name = "topic_id", nullable = false)
    private UUID topicId;

    @Column(name = "taught_on", nullable = false)
    private LocalDate taughtOn;

    @Column(name = "periods", nullable = false)
    private Short periods;

    @Column(name = "content_covered", nullable = false, length = 1000)
    private String contentCovered;

    @Column(name = "remarks", length = 1000)
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private ETeachingRecordStatus status;

    @Column(name = "submitted_by_user_id", nullable = false)
    private UUID submittedByUserId;

    @Column(name = "reviewed_at")
    private OffsetDateTime reviewedAt;

    @Column(name = "reviewed_by_user_id")
    private UUID reviewedByUserId;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;
}
