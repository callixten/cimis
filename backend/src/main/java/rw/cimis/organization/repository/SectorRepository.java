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
import rw.cimis.organization.domain.Sector;

@Repository
public interface SectorRepository extends JpaRepository<Sector, UUID> {

    /** @param q a lower-case LIKE pattern, or '' for any */
    @Query("""
            SELECT s FROM Sector s
            WHERE (:q = '' OR lower(s.name) LIKE :q OR lower(s.code) LIKE :q)
              AND (:districtId IS NULL OR s.districtId = :districtId)
              AND (:provinceId IS NULL OR s.districtId IN
                    (SELECT d.id FROM District d WHERE d.provinceId = :provinceId))
            ORDER BY s.name
            """)
    Page<Sector> search(@Param("q") String q, @Param("provinceId") UUID provinceId,
            @Param("districtId") UUID districtId, Pageable pageable);

    List<Sector> findByDistrictIdAndStateOrderByName(UUID districtId, EEntityState state);

    long countByDistrictIdAndState(UUID districtId, EEntityState state);
}
