package rw.cimis.planning.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.planning.domain.PlannedLesson;

@Repository
public interface PlannedLessonRepository extends JpaRepository<PlannedLesson, UUID> {
}
