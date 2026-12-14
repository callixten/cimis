package rw.cimis.assignment.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.assignment.domain.TeachingAssignment;

@Repository
public interface TeachingAssignmentRepository extends JpaRepository<TeachingAssignment, UUID> {

    String VIEW_SELECT = """
            SELECT ta.id               AS assignmentId,
                   ta.teacher_user_id  AS teacherUserId,
                   ta.syllabus_id      AS syllabusId,
                   cg.id               AS classGroupId,
                   cg.name             AS classGroupName,
                   cg.school_id        AS schoolId,
                   cg.academic_year_id AS academicYearId,
                   g.code              AS gradeCode,
                   g.name              AS gradeName,
                   g.level_band        AS levelBand,
                   s.id                AS subjectId,
                   s.code              AS subjectCode,
                   s.name              AS subjectName,
                   sy.periods_per_week AS periodsPerWeek
            FROM teaching_assignment ta
            JOIN class_group cg ON cg.id = ta.class_group_id
            JOIN grade g        ON g.id = cg.grade_id
            JOIN syllabus sy    ON sy.id = ta.syllabus_id
            JOIN subject s      ON s.id = sy.subject_id
            """;

    /** A teacher's active assignments in one academic year, in grade then subject order. */
    @Query(value = VIEW_SELECT + """
            WHERE ta.teacher_user_id = :teacherId
              AND ta.state = 'ACTIVE'
              AND cg.academic_year_id = :academicYearId
            ORDER BY g.sort_order, cg.name, s.name
            """, nativeQuery = true)
    List<AssignmentView> findViewsByTeacher(@Param("teacherId") UUID teacherId,
            @Param("academicYearId") UUID academicYearId);

    @Query(value = VIEW_SELECT + " WHERE ta.id = :id", nativeQuery = true)
    Optional<AssignmentView> findView(@Param("id") UUID id);

    /** A school's active assignments in one year. Bounded by school and year (classes x subjects). */
    @Query(value = VIEW_SELECT + """
            WHERE cg.school_id = :schoolId
              AND cg.academic_year_id = :academicYearId
              AND ta.state = 'ACTIVE'
            ORDER BY g.sort_order, cg.name, s.name
            """, nativeQuery = true)
    List<AssignmentView> findViewsBySchool(@Param("schoolId") UUID schoolId,
            @Param("academicYearId") UUID academicYearId);

    Optional<TeachingAssignment> findByClassGroupIdAndSyllabusIdAndState(UUID classGroupId, UUID syllabusId,
            rw.cimis.common.domain.EEntityState state);

    long countByClassGroupIdAndState(UUID classGroupId, rw.cimis.common.domain.EEntityState state);

    long countByTeacherUserIdAndState(UUID teacherUserId, rw.cimis.common.domain.EEntityState state);

    /** A teacher's active assignments in classes of one academic year. */
    @Query(value = """
            SELECT count(*) FROM teaching_assignment ta
            JOIN class_group cg ON cg.id = ta.class_group_id
            WHERE ta.teacher_user_id = :teacherId
              AND ta.state = 'ACTIVE'
              AND cg.academic_year_id = :academicYearId
            """, nativeQuery = true)
    long countActiveForTeacherInYear(@Param("teacherId") UUID teacherId,
            @Param("academicYearId") UUID academicYearId);

    /** Everything a screen needs to label an assignment, in one row. */
    interface AssignmentView {
        UUID getAssignmentId();

        UUID getTeacherUserId();

        UUID getSyllabusId();

        UUID getClassGroupId();

        String getClassGroupName();

        UUID getSchoolId();

        UUID getAcademicYearId();

        String getGradeCode();

        String getGradeName();

        String getLevelBand();

        UUID getSubjectId();

        String getSubjectCode();

        String getSubjectName();

        Short getPeriodsPerWeek();
    }
}
