package rw.cimis.curriculum.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rw.cimis.curriculum.domain.LearningOutcome;

@Repository
public interface LearningOutcomeRepository extends JpaRepository<LearningOutcome, UUID> {

    List<LearningOutcome> findByTopicIdInOrderBySeqNo(Collection<UUID> topicIds);
}
