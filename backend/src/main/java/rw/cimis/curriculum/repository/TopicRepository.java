package rw.cimis.curriculum.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.curriculum.domain.Topic;

@Repository
public interface TopicRepository extends JpaRepository<Topic, UUID> {

    /** A syllabus's active topics for one term, in teaching order (unit, then topic). */
    @Query(value = """
            SELECT t.id              AS topicId,
                   u.unit_no         AS unitNo,
                   u.title           AS unitTitle,
                   t.topic_no        AS topicNo,
                   t.title           AS title,
                   t.planned_periods AS plannedPeriods,
                   t.planned_term_no AS plannedTermNo
            FROM topic t
            JOIN curriculum_unit u ON u.id = t.unit_id
            WHERE u.syllabus_id = :syllabusId
              AND t.planned_term_no = :termNo
              AND t.state = 'ACTIVE' AND u.state = 'ACTIVE'
            ORDER BY u.unit_no, t.topic_no
            """, nativeQuery = true)
    List<TopicView> findTermTopics(@Param("syllabusId") UUID syllabusId, @Param("termNo") short termNo);

    @Query(value = """
            SELECT EXISTS (SELECT 1 FROM topic t JOIN curriculum_unit u ON u.id = t.unit_id
                           WHERE t.id = :topicId AND u.syllabus_id = :syllabusId AND t.state = 'ACTIVE')
            """, nativeQuery = true)
    boolean belongsToSyllabus(@Param("topicId") UUID topicId, @Param("syllabusId") UUID syllabusId);

    List<Topic> findByUnitIdInOrderByTopicNo(java.util.Collection<UUID> unitIds);

    interface TopicView {
        UUID getTopicId();

        Short getUnitNo();

        String getUnitTitle();

        Short getTopicNo();

        String getTitle();

        Short getPlannedPeriods();

        Short getPlannedTermNo();
    }
}
