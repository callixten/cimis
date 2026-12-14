package rw.cimis.curriculum.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import rw.cimis.curriculum.domain.CurriculumUnit;

public interface CurriculumUnitRepository extends JpaRepository<CurriculumUnit, UUID> {

    List<CurriculumUnit> findBySyllabusIdOrderByUnitNo(UUID syllabusId);
}
