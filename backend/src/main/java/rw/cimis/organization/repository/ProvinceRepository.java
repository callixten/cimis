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
import rw.cimis.organization.domain.Province;

@Repository
public interface ProvinceRepository extends JpaRepository<Province, UUID> {

    /** @param q a lower-case LIKE pattern, or '' for any */
    @Query("""
            SELECT p FROM Province p
            WHERE (:q = '' OR lower(p.name) LIKE :q OR lower(p.code) LIKE :q)
            ORDER BY p.name
            """)
    Page<Province> search(@Param("q") String q, Pageable pageable);

    List<Province> findByStateOrderByName(EEntityState state);
}
