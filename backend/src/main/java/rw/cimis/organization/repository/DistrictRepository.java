package rw.cimis.organization.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.organization.domain.District;

@Repository
public interface DistrictRepository extends JpaRepository<District, UUID> {
}
