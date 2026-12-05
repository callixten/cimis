package rw.cimis.school.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.common.domain.EEntityState;
import rw.cimis.school.domain.StudentEnrollment;

@Repository
public interface StudentEnrollmentRepository extends JpaRepository<StudentEnrollment, UUID> {

    Optional<StudentEnrollment> findByStudentIdAndAcademicYearIdAndState(UUID studentId, UUID academicYearId,
            EEntityState state);

    long countByClassGroupIdAndState(UUID classGroupId, EEntityState state);
}
