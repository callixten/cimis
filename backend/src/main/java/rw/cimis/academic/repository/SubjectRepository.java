package rw.cimis.academic.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import rw.cimis.academic.domain.Subject;

public interface SubjectRepository extends JpaRepository<Subject, UUID> {

    List<Subject> findAllByOrderByNameAsc();
}
