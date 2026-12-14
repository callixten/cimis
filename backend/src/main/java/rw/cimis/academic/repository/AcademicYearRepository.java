package rw.cimis.academic.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.domain.EYearStatus;
import rw.cimis.common.domain.EEntityState;

@Repository
public interface AcademicYearRepository extends JpaRepository<AcademicYear, UUID> {

    List<AcademicYear> findAllByOrderByStartDateDesc();

    Optional<AcademicYear> findFirstByStatusAndState(EYearStatus status, EEntityState state);

    /** Bounded by construction: one row per academic year. */
    List<AcademicYear> findByStatusInAndStateOrderByStartDateDesc(Collection<EYearStatus> statuses,
            EEntityState state);

    /** The year just before one starting on {@code startDate}. */
    Optional<AcademicYear> findFirstByStartDateBeforeAndStateOrderByStartDateDesc(LocalDate startDate,
            EEntityState state);
}
