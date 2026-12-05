package rw.cimis.curriculum.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.curriculum.domain.Pathway;

@Repository
public interface PathwayRepository extends JpaRepository<Pathway, UUID> {

    List<Pathway> findAllByOrderBySortOrderAscNameAsc();
}
