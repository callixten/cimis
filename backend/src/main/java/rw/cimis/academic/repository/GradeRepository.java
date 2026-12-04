package rw.cimis.academic.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.academic.domain.Grade;

@Repository
public interface GradeRepository extends JpaRepository<Grade, UUID> {

    List<Grade> findAllByOrderBySortOrderAscCodeAsc();
}
