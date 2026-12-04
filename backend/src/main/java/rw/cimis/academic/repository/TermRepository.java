package rw.cimis.academic.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.academic.domain.Term;

@Repository
public interface TermRepository extends JpaRepository<Term, UUID> {

    /** Terms ordered by start date, the one containing {@code day} first if there is one. */
    @Query("""
            SELECT t FROM Term t
            WHERE t.state = rw.cimis.common.domain.EEntityState.ACTIVE
            ORDER BY CASE WHEN t.startDate <= :day AND t.endDate >= :day THEN 0
                          WHEN t.startDate > :day THEN 1 ELSE 2 END,
                     CASE WHEN t.startDate > :day THEN t.startDate END ASC,
                     t.endDate DESC
            """)
    List<Term> findOrderedForDay(@Param("day") LocalDate day);

    List<Term> findByAcademicYearIdOrderByTermNo(UUID academicYearId);
}
