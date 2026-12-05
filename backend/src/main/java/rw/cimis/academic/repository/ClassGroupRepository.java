package rw.cimis.academic.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.academic.domain.ClassGroup;

@Repository
public interface ClassGroupRepository extends JpaRepository<ClassGroup, UUID> {

    /** One school's classes in one year with their grade and head counts. Bounded by school and year. */
    @Query(value = """
            SELECT cg.id AS id, cg.name AS name, cg.state AS state, cg.academic_year_id AS academicYearId,
                   g.id AS gradeId, g.code AS gradeCode, g.name AS gradeName, g.level_band AS levelBand,
                   lv.id AS levelId, lv.name AS levelName,
                   co.id AS combinationId, co.code AS combinationCode, co.name AS combinationName,
                   (SELECT count(*) FROM student_enrollment en
                     WHERE en.class_group_id = cg.id AND en.state = 'ACTIVE') AS students,
                   (SELECT count(*) FROM teaching_assignment ta
                     WHERE ta.class_group_id = cg.id AND ta.state = 'ACTIVE') AS assignments
            FROM class_group cg
            JOIN grade g ON g.id = cg.grade_id
            JOIN education_level lv ON lv.id = g.level_id
            LEFT JOIN combination co ON co.id = cg.combination_id
            WHERE cg.school_id = :schoolId AND cg.academic_year_id = :yearId
            ORDER BY g.sort_order, cg.name
            """, nativeQuery = true)
    List<ClassView> findViews(@Param("schoolId") UUID schoolId, @Param("yearId") UUID yearId);

    long countBySchoolIdAndAcademicYearIdAndState(UUID schoolId, UUID academicYearId,
            rw.cimis.common.domain.EEntityState state);

    /** Active classes of a school whose grade is at one level (any year). */
    @Query(value = """
            SELECT count(*) FROM class_group cg JOIN grade g ON g.id = cg.grade_id
            WHERE cg.school_id = :schoolId AND g.level_id = :levelId AND cg.state = 'ACTIVE'
            """, nativeQuery = true)
    long countActiveAtLevel(@Param("schoolId") UUID schoolId, @Param("levelId") UUID levelId);

    /** Active classes in any school whose grade is at one level. */
    @Query(value = """
            SELECT count(*) FROM class_group cg JOIN grade g ON g.id = cg.grade_id
            WHERE g.level_id = :levelId AND cg.state = 'ACTIVE'
            """, nativeQuery = true)
    long countActiveAtLevelEverywhere(@Param("levelId") UUID levelId);

    /** The school's active classes following one combination, any year. */
    List<ClassGroup> findBySchoolIdAndCombinationIdAndState(UUID schoolId, UUID combinationId,
            rw.cimis.common.domain.EEntityState state);

    interface ClassView {
        UUID getId();

        String getName();

        String getState();

        UUID getAcademicYearId();

        UUID getGradeId();

        String getGradeCode();

        String getGradeName();

        String getLevelBand();

        UUID getLevelId();

        String getLevelName();

        UUID getCombinationId();

        String getCombinationCode();

        String getCombinationName();

        Long getStudents();

        Long getAssignments();
    }
}
