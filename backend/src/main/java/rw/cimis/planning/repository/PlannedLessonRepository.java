package rw.cimis.planning.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import rw.cimis.planning.domain.PlannedLesson;

public interface PlannedLessonRepository extends JpaRepository<PlannedLesson, UUID> {
}
