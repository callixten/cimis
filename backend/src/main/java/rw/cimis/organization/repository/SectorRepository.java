package rw.cimis.organization.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.organization.domain.Sector;

@Repository
public interface SectorRepository extends JpaRepository<Sector, UUID> {
}
