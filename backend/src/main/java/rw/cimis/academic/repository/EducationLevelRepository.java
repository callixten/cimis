package rw.cimis.academic.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import rw.cimis.academic.domain.EducationLevel;

@Repository
public interface EducationLevelRepository extends JpaRepository<EducationLevel, UUID> {

    List<EducationLevel> findAllByOrderBySortOrderAscNameAsc();

    /** How many schools offer each level. */
    @Query(value = "SELECT level_id AS levelId, count(*) AS total FROM school_level GROUP BY level_id",
            nativeQuery = true)
    List<LevelCount> countSchoolsPerLevel();

    interface LevelCount {
        UUID getLevelId();

        Long getTotal();
    }
}
