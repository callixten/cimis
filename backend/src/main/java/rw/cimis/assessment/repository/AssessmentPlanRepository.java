package rw.cimis.assessment.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.assessment.domain.AssessmentPlan;

@Repository
public interface AssessmentPlanRepository extends JpaRepository<AssessmentPlan, UUID> {

    /**
     * Upcoming assessments that concern a teacher: school-wide ones, plus those for a class or
     * subject the teacher is assigned to. Bounded by one school and one term.
     */
    @Query(value = """
            SELECT ap.id AS id, ap.kind AS kind, ap.title AS title, ap.scheduled_on AS scheduledOn,
                   ap.preparation_pct AS preparationPct, cg.name AS classGroupName, s.name AS subjectName
            FROM assessment_plan ap
            LEFT JOIN class_group cg ON cg.id = ap.class_group_id
            LEFT JOIN subject s ON s.id = ap.subject_id
            WHERE ap.school_id = :schoolId AND ap.term_id = :termId AND ap.state = 'ACTIVE'
              AND ap.scheduled_on >= :today
              AND (ap.class_group_id IS NULL OR ap.class_group_id IN (
                       SELECT ta.class_group_id FROM teaching_assignment ta
                       WHERE ta.teacher_user_id = :teacherId AND ta.state = 'ACTIVE'))
              AND (ap.subject_id IS NULL OR ap.subject_id IN (
                       SELECT sy.subject_id FROM teaching_assignment ta JOIN syllabus sy ON sy.id = ta.syllabus_id
                       WHERE ta.teacher_user_id = :teacherId AND ta.state = 'ACTIVE'))
            ORDER BY ap.scheduled_on
            """, nativeQuery = true)
    List<AssessmentView> findUpcomingForTeacher(@Param("schoolId") UUID schoolId, @Param("termId") UUID termId,
            @Param("teacherId") UUID teacherId, @Param("today") LocalDate today);

    interface AssessmentView {
        UUID getId();

        String getKind();

        String getTitle();

        LocalDate getScheduledOn();

        Short getPreparationPct();

        String getClassGroupName();

        String getSubjectName();
    }
}
