package rw.cimis.school.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.school.domain.SchoolLogo;

@Repository
public interface SchoolLogoRepository extends JpaRepository<SchoolLogo, UUID> {
}
