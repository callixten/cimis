package rw.cimis.security.service;

import java.util.UUID;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.organization.domain.District;
import rw.cimis.organization.domain.School;
import rw.cimis.organization.domain.Sector;
import rw.cimis.organization.repository.DistrictRepository;
import rw.cimis.organization.repository.SchoolRepository;
import rw.cimis.organization.repository.SectorRepository;
import rw.cimis.security.domain.EOrgLevel;
import rw.cimis.security.domain.EUserRole;
import rw.cimis.security.model.ViewAsScope;

/**
 * Resolves a level and unit to the role and scope ids it stands for. Cached, because the filter
 * asks on every request a System Administrator makes while viewing as a level; evicted by any
 * organisation edit, so a renamed or deactivated unit never lingers.
 */
@Component
@RequiredArgsConstructor
public class ViewAsScopeLookup {

    public static final String CACHE = "viewAsScope";

    private final DistrictRepository districtRepository;
    private final SectorRepository sectorRepository;
    private final SchoolRepository schoolRepository;

    /** @return null when the unit does not exist or is inactive (never cached) */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CACHE, key = "#level.name() + ':' + (#orgId == null ? '' : #orgId.toString())",
            unless = "#result == null")
    public ViewAsScope lookup(final EOrgLevel level, final UUID orgId) {
        return switch (level) {
            case NATIONAL -> new ViewAsScope(level, null, "National", EUserRole.NATIONAL_ADMIN, null, null, null);
            case DISTRICT -> districtRepository.findById(orgId).filter(District::isActive)
                    .map(d -> new ViewAsScope(level, d.getId(), d.getName(), EUserRole.DISTRICT_ADMIN,
                            d.getId(), null, null))
                    .orElse(null);
            case SECTOR -> sectorRepository.findById(orgId).filter(Sector::isActive)
                    .map(s -> new ViewAsScope(level, s.getId(), s.getName(), EUserRole.SECTOR_ADMIN,
                            s.getDistrictId(), s.getId(), null))
                    .orElse(null);
            case SCHOOL -> schoolRepository.findById(orgId).filter(School::isActive)
                    .flatMap(school -> sectorRepository.findById(school.getSectorId())
                            .map(sector -> new ViewAsScope(level, school.getId(), school.getName(),
                                    EUserRole.HEAD_TEACHER, sector.getDistrictId(), sector.getId(),
                                    school.getId())))
                    .orElse(null);
        };
    }

    @CacheEvict(cacheNames = CACHE, allEntries = true)
    public void evictAll() {
        // Annotation-driven.
    }
}
