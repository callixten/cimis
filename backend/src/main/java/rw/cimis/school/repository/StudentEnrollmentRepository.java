package rw.cimis.school.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import rw.cimis.common.domain.EEntityState;
import rw.cimis.school.domain.StudentEnrollment;

public interface StudentEnrollmentRepository extends JpaRepository<StudentEnrollment, UUID> {

    Optional<StudentEnrollment> findByStudentIdAndAcademicYearIdAndState(UUID studentId, UUID academicYearId,
            EEntityState state);

    long countByClassGroupIdAndState(UUID classGroupId, EEntityState state);
}
