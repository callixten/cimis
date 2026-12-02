package rw.cimis.organization.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.common.exception.AccessDeniedException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.organization.domain.School;
import rw.cimis.organization.domain.Sector;
import rw.cimis.organization.repository.SchoolRepository;
import rw.cimis.organization.repository.SectorRepository;
import rw.cimis.security.model.CurrentUserContext;

/**
 * The one place that decides which part of the country a caller may see.
 *
 * <p>{@code RouteAuthorization} decides which <i>roles</i> reach an endpoint; this decides which
 * <i>rows</i>. Every service that takes a school, sector or district id from a request passes it
 * through here first. The scope comes from the caller's token - never from a request parameter -
 * so a district administrator cannot widen their view by editing a URL.
 */
@Service
@RequiredArgsConstructor
public class OrgScopeService {

    private final SchoolRepository schoolRepository;
    private final SectorRepository sectorRepository;

    /** Refuses unless the caller's scope contains this school. */
    @Transactional(readOnly = true)
    public void requireSchoolAccess(final CurrentUserContext caller, final UUID schoolId) {
        if (!canSeeSchool(caller, schoolId)) {
            throw new AccessDeniedException("That school is outside your area.");
        }
    }

    @Transactional(readOnly = true)
    public boolean canSeeSchool(final CurrentUserContext caller, final UUID schoolId) {
        return switch (caller.role().getScopeLevel()) {
            case NATIONAL -> true;
            case SCHOOL -> schoolId.equals(caller.schoolId());
            case SECTOR -> sectorOf(schoolId).getId().equals(caller.sectorId());
            case DISTRICT -> sectorOf(schoolId).getDistrictId().equals(caller.districtId());
        };
    }

    private Sector sectorOf(final UUID schoolId) {
        final School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", schoolId));
        return sectorRepository.findById(school.getSectorId())
                .orElseThrow(() -> new ResourceNotFoundException("Sector", "id", school.getSectorId()));
    }
}
