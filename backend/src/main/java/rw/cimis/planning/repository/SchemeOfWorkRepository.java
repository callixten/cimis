package rw.cimis.planning.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import rw.cimis.planning.domain.SchemeOfWork;

public interface SchemeOfWorkRepository extends JpaRepository<SchemeOfWork, UUID> {
}
