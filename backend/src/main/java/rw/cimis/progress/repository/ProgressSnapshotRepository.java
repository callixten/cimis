package rw.cimis.progress.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import rw.cimis.progress.domain.ProgressSnapshot;

public interface ProgressSnapshotRepository extends JpaRepository<ProgressSnapshot, UUID> {
}
