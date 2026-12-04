package rw.cimis.curriculum.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.curriculum.domain.CurriculumUnit;

@Repository
public interface CurriculumUnitRepository extends JpaRepository<CurriculumUnit, UUID> {

    List<CurriculumUnit> findBySyllabusIdOrderByUnitNo(UUID syllabusId);
}
