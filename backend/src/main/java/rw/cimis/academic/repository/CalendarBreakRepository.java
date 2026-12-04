package rw.cimis.academic.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.academic.domain.CalendarBreak;
import rw.cimis.common.domain.EEntityState;

@Repository
public interface CalendarBreakRepository extends JpaRepository<CalendarBreak, UUID> {

    List<CalendarBreak> findByTermIdAndState(UUID termId, EEntityState state);

    List<CalendarBreak> findByTermIdOrderByStartDate(UUID termId);
}
