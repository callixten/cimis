package rw.cimis.curriculum.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.curriculum.domain.Combination;

@Repository
public interface CombinationRepository extends JpaRepository<Combination, UUID> {

    List<Combination> findAllByOrderByCodeAsc();

    List<Combination> findByPathwayIdOrderByCodeAsc(UUID pathwayId);
}
