package rw.cimis.academic.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.academic.domain.Subject;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, UUID> {
}
