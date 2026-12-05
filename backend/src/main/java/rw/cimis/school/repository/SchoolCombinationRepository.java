package rw.cimis.school.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.common.domain.EEntityState;
import rw.cimis.school.domain.SchoolCombination;

@Repository
public interface SchoolCombinationRepository extends JpaRepository<SchoolCombination, UUID> {

    List<SchoolCombination> findBySchoolIdAndState(UUID schoolId, EEntityState state);

    boolean existsBySchoolIdAndCombinationIdAndState(UUID schoolId, UUID combinationId, EEntityState state);

    /** Combinations a school offers whose pathway is at one level. */
    @Query(value = """
            SELECT count(*) FROM school_combination sc
            JOIN combination c ON c.id = sc.combination_id
            JOIN pathway p ON p.id = c.pathway_id
            WHERE sc.school_id = :schoolId AND p.level_id = :levelId AND sc.state = 'ACTIVE'
            """, nativeQuery = true)
    long countOfferedAtLevel(@Param("schoolId") UUID schoolId, @Param("levelId") UUID levelId);
}
