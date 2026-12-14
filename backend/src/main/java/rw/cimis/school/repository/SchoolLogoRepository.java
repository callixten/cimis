package rw.cimis.school.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import rw.cimis.school.domain.SchoolLogo;

public interface SchoolLogoRepository extends JpaRepository<SchoolLogo, UUID> {
}
