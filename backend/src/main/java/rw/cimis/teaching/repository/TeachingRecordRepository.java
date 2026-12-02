package rw.cimis.teaching.repository;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.teaching.domain.TeachingRecord;

@Repository
public interface TeachingRecordRepository extends JpaRepository<TeachingRecord, UUID> {

    /**
     * Validated and pending periods per topic for one assignment. Progress counts only the
     * validated column; pending is shown so a teacher sees what is waiting on the head teacher.
     */
    @Query(value = """
            SELECT topic_id AS topicId,
                   COALESCE(SUM(periods) FILTER (WHERE status = 'VALIDATED'), 0) AS validatedPeriods,
                   COALESCE(SUM(periods) FILTER (WHERE status = 'SUBMITTED'), 0) AS pendingPeriods
            FROM teaching_record
            WHERE assignment_id = :assignmentId AND state = 'ACTIVE'
            GROUP BY topic_id
            """, nativeQuery = true)
    List<TopicPeriods> sumPeriodsByTopic(@Param("assignmentId") UUID assignmentId);

    interface TopicPeriods {
        UUID getTopicId();

        Long getValidatedPeriods();

        Long getPendingPeriods();
    }

    /** Validated periods taught in {@code [from, to]}: the numerator of the teaching pace. */
    @Query(value = """
            SELECT COALESCE(SUM(periods), 0) FROM teaching_record
            WHERE assignment_id = :assignmentId AND state = 'ACTIVE' AND status = 'VALIDATED'
              AND taught_on BETWEEN :from AND :to
            """, nativeQuery = true)
    long sumValidatedPeriodsBetween(@Param("assignmentId") UUID assignmentId,
            @Param("from") LocalDate from, @Param("to") LocalDate to);

    String RECORD_VIEW_SELECT = """
            SELECT tr.id                AS id,
                   tr.assignment_id     AS assignmentId,
                   tr.taught_on         AS taughtOn,
                   tr.periods           AS periods,
                   tr.content_covered   AS contentCovered,
                   tr.remarks           AS remarks,
                   tr.status            AS status,
                   tr.rejection_reason  AS rejectionReason,
                   tr.created_at        AS submittedAt,
                   tr.reviewed_at       AS reviewedAt,
                   teacher.full_name    AS teacherName,
                   reviewer.full_name   AS reviewerName,
                   cg.name              AS classGroupName,
                   g.name               AS gradeName,
                   s.name               AS subjectName,
                   u.unit_no            AS unitNo,
                   t.topic_no           AS topicNo,
                   t.title              AS topicTitle
            FROM teaching_record tr
            JOIN teaching_assignment ta ON ta.id = tr.assignment_id
            JOIN class_group cg         ON cg.id = ta.class_group_id
            JOIN grade g                ON g.id = cg.grade_id
            JOIN syllabus sy            ON sy.id = ta.syllabus_id
            JOIN subject s              ON s.id = sy.subject_id
            JOIN topic t                ON t.id = tr.topic_id
            JOIN curriculum_unit u      ON u.id = t.unit_id
            JOIN app_user teacher       ON teacher.id = tr.submitted_by_user_id
            LEFT JOIN app_user reviewer ON reviewer.id = tr.reviewed_by_user_id
            """;

    /** The validation queue of one school, oldest first. */
    @Query(value = RECORD_VIEW_SELECT + """
            WHERE cg.school_id = :schoolId AND tr.status = 'SUBMITTED' AND tr.state = 'ACTIVE'
            ORDER BY tr.taught_on, tr.created_at
            """, countQuery = """
            SELECT COUNT(*) FROM teaching_record tr
            JOIN teaching_assignment ta ON ta.id = tr.assignment_id
            JOIN class_group cg ON cg.id = ta.class_group_id
            WHERE cg.school_id = :schoolId AND tr.status = 'SUBMITTED' AND tr.state = 'ACTIVE'
            """, nativeQuery = true)
    Page<RecordView> findPendingBySchool(@Param("schoolId") UUID schoolId, Pageable pageable);

    /** A teacher's own records, newest first. */
    @Query(value = RECORD_VIEW_SELECT + """
            WHERE tr.submitted_by_user_id = :userId AND tr.state = 'ACTIVE'
            ORDER BY tr.taught_on DESC, tr.created_at DESC
            """, countQuery = """
            SELECT COUNT(*) FROM teaching_record tr
            WHERE tr.submitted_by_user_id = :userId AND tr.state = 'ACTIVE'
            """, nativeQuery = true)
    Page<RecordView> findBySubmitter(@Param("userId") UUID userId, Pageable pageable);

    @Query(value = RECORD_VIEW_SELECT + " WHERE tr.id = :id", nativeQuery = true)
    RecordView findView(@Param("id") UUID id);

    interface RecordView {
        UUID getId();

        UUID getAssignmentId();

        LocalDate getTaughtOn();

        Short getPeriods();

        String getContentCovered();

        String getRemarks();

        String getStatus();

        String getRejectionReason();

        Instant getSubmittedAt();

        Instant getReviewedAt();

        String getTeacherName();

        String getReviewerName();

        String getClassGroupName();

        String getGradeName();

        String getSubjectName();

        Short getUnitNo();

        Short getTopicNo();

        String getTopicTitle();
    }
}
