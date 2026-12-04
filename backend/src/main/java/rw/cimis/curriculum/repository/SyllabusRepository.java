package rw.cimis.curriculum.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.curriculum.domain.Syllabus;

@Repository
public interface SyllabusRepository extends JpaRepository<Syllabus, UUID> {

    List<Syllabus> findByCurriculumVersionId(UUID curriculumVersionId);
}
