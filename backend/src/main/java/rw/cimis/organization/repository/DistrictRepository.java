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
import rw.cimis.organization.domain.District;

@Repository
public interface DistrictRepository extends JpaRepository<District, UUID> {

    /** @param q a lower-case LIKE pattern, or '' for any */
    @Query("""
            SELECT d FROM District d
            WHERE (:q = '' OR lower(d.name) LIKE :q OR lower(d.code) LIKE :q)
              AND (:provinceId IS NULL OR d.provinceId = :provinceId)
            ORDER BY d.name
            """)
    Page<District> search(@Param("q") String q, @Param("provinceId") UUID provinceId, Pageable pageable);

    List<District> findByStateOrderByName(EEntityState state);

    List<District> findByProvinceIdAndStateOrderByName(UUID provinceId, EEntityState state);
}
