package rw.cimis.school.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import rw.cimis.common.domain.EEntityState;
import rw.cimis.school.domain.SchoolStaffYear;

public interface SchoolStaffYearRepository extends JpaRepository<SchoolStaffYear, UUID> {

    Optional<SchoolStaffYear> findByUserIdAndAcademicYearIdAndState(UUID userId, UUID academicYearId,
            EEntityState state);

    /** One school's roster for one year. Bounded by one school's staff. */
    List<SchoolStaffYear> findBySchoolIdAndAcademicYearIdAndState(UUID schoolId, UUID academicYearId,
            EEntityState state);
}
