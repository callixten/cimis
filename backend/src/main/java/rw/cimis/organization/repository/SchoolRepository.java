package rw.cimis.organization.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.organization.domain.School;

@Repository
public interface SchoolRepository extends JpaRepository<School, UUID> {
}
