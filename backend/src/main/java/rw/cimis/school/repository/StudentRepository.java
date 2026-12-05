package rw.cimis.school.repository;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.common.domain.EEntityState;
import rw.cimis.school.domain.Student;

@Repository
public interface StudentRepository extends JpaRepository<Student, UUID> {

    /** Joins the student's class in the chosen year; empty filters are passed as ''. */
    String FROM = """
            FROM student st
            LEFT JOIN student_enrollment en ON en.student_id = st.id AND en.state = 'ACTIVE'
                  AND en.academic_year_id = :yearId
            LEFT JOIN class_group cg ON cg.id = en.class_group_id
            WHERE st.school_id = :schoolId
              AND (:q = '' OR lower(st.full_name) LIKE :q OR lower(st.student_code) LIKE :q)
              AND (:classGroupId = '' OR CAST(cg.id AS text) = :classGroupId)
              AND (:state = '' OR st.state = :state)
            """;

    @Query(value = """
            SELECT st.id AS id, st.student_code AS studentCode, st.full_name AS fullName, st.sex AS sex,
                   st.date_of_birth AS dateOfBirth, st.guardian_phone AS guardianPhone,
                   cg.id AS classGroupId, cg.name AS classGroupName, st.state AS state
            """ + FROM + " ORDER BY lower(st.full_name), st.id",
            countQuery = "SELECT count(*) " + FROM,
            nativeQuery = true)
    Page<StudentView> search(@Param("schoolId") UUID schoolId, @Param("yearId") UUID yearId, @Param("q") String q,
            @Param("classGroupId") String classGroupId, @Param("state") String state, Pageable pageable);

    long countBySchoolIdAndState(UUID schoolId, EEntityState state);

    interface StudentView {
        UUID getId();

        String getStudentCode();

        String getFullName();

        String getSex();

        LocalDate getDateOfBirth();

        String getGuardianPhone();

        UUID getClassGroupId();

        String getClassGroupName();

        String getState();
    }
}
