package rw.cimis.progress.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.progress.domain.ProgressSnapshot;

@Repository
public interface ProgressSnapshotRepository extends JpaRepository<ProgressSnapshot, UUID> {
}
