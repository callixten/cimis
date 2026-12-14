package rw.cimis.curriculum.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import rw.cimis.curriculum.domain.CurriculumVersion;

public interface CurriculumVersionRepository extends JpaRepository<CurriculumVersion, UUID> {

    List<CurriculumVersion> findAllByOrderByEffectiveFromDesc();
}
