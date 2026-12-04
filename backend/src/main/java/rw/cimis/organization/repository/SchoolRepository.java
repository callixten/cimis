package rw.cimis.organization.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.common.domain.EEntityState;
import rw.cimis.organization.domain.School;

@Repository
public interface SchoolRepository extends JpaRepository<School, UUID> {

    /** @param q a lower-case LIKE pattern, or '' for any */
    @Query("""
            SELECT s FROM School s
            WHERE (:q = '' OR lower(s.name) LIKE :q OR lower(s.code) LIKE :q)
              AND (:sectorId IS NULL OR s.sectorId = :sectorId)
              AND (:districtId IS NULL OR s.sectorId IN
                    (SELECT x.id FROM Sector x WHERE x.districtId = :districtId))
              AND (:provinceId IS NULL OR s.sectorId IN
                    (SELECT x.id FROM Sector x, District d WHERE x.districtId = d.id AND d.provinceId = :provinceId))
            ORDER BY s.name
            """)
    Page<School> search(@Param("q") String q, @Param("provinceId") UUID provinceId,
            @Param("districtId") UUID districtId, @Param("sectorId") UUID sectorId, Pageable pageable);

    List<School> findBySectorIdAndStateOrderByName(UUID sectorId, EEntityState state);

    long countBySectorIdAndState(UUID sectorId, EEntityState state);
}
