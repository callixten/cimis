package rw.cimis.curriculum.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.curriculum.domain.Syllabus;

@Repository
public interface SyllabusRepository extends JpaRepository<Syllabus, UUID> {

    List<Syllabus> findByCurriculumVersionId(UUID curriculumVersionId);

    /**
     * The courses a school can allocate for some grades: active syllabi of published curriculum
     * versions. Per subject, combination-specific rows come before common ones and newer versions
     * before older, so a caller keeping the first per subject (after filtering by the class's
     * combination) gets the right one.
     */
    @Query(value = """
            SELECT sy.id AS syllabusId, sy.grade_id AS gradeId, sy.periods_per_week AS periodsPerWeek,
                   s.id AS subjectId, s.code AS subjectCode, s.name AS subjectName,
                   cv.code AS curriculumCode, sy.combination_id AS combinationId
            FROM syllabus sy
            JOIN curriculum_version cv ON cv.id = sy.curriculum_version_id
            JOIN subject s ON s.id = sy.subject_id
            WHERE sy.grade_id IN (:gradeIds) AND sy.state = 'ACTIVE'
              AND cv.status = 'PUBLISHED' AND cv.state = 'ACTIVE'
            ORDER BY s.name, (sy.combination_id IS NULL), cv.effective_from DESC
            """, nativeQuery = true)
    List<CourseView> findPublishedCourses(@Param("gradeIds") List<UUID> gradeIds);

    interface CourseView {
        UUID getSyllabusId();

        UUID getGradeId();

        Short getPeriodsPerWeek();

        UUID getSubjectId();

        String getSubjectCode();

        String getSubjectName();

        String getCurriculumCode();

        UUID getCombinationId();
    }
}
