package rw.cimis.admin.service;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.admin.dto.OrgOptionDto;
import rw.cimis.admin.dto.OrgUnitDto;
import rw.cimis.admin.dto.OrgUnitFilter;
import rw.cimis.admin.dto.OrgUnitRequest;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.BaseEntity;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.common.util.PageRequestUtils;
import rw.cimis.organization.domain.District;
import rw.cimis.organization.domain.EOrgUnit;
import rw.cimis.organization.domain.Province;
import rw.cimis.organization.domain.School;
import rw.cimis.organization.domain.Sector;
import rw.cimis.organization.repository.DistrictRepository;
import rw.cimis.organization.repository.ProvinceRepository;
import rw.cimis.organization.repository.SchoolRepository;
import rw.cimis.organization.repository.SectorRepository;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.repository.AppUserRepository;
import rw.cimis.security.service.ViewAsScopeLookup;

/**
 * Provinces, districts, sectors and schools.
 *
 * <p>Provinces, districts and sectors are loaded as reference data (V3); provinces are fixed by
 * law and read-only here. Units are deactivated, never deleted: teaching records, accounts and the
 * audit trail still point at them. A unit with active children or (for a school) active accounts
 * cannot be deactivated until those are dealt with.
 */
@Service
@RequiredArgsConstructor
public class AdminOrgService {

    private final ProvinceRepository provinceRepository;
    private final DistrictRepository districtRepository;
    private final SectorRepository sectorRepository;
    private final SchoolRepository schoolRepository;
    private final AppUserRepository userRepository;
    private final ViewAsScopeLookup viewAsScopeLookup;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public PageResponseDto<OrgUnitDto> search(final EOrgUnit level, final OrgUnitFilter f, final int page,
            final int size) {
        final String q = f.q() == null || f.q().isBlank() ? "" : "%" + f.q().trim().toLowerCase() + "%";
        final Pageable pageable = PageRequestUtils.unsortedClamped(page, size);
        return switch (level) {
            case PROVINCE -> PageResponseDto.from(provinceRepository.search(q, pageable), this::toDto);
            case DISTRICT -> {
                final var rows = districtRepository.search(q, f.provinceId(), pageable);
                final Addresses a = addresses(Set.of(), ids(rows.getContent(), BaseEntity::getId));
                yield PageResponseDto.from(rows, d -> toDto(d, a));
            }
            case SECTOR -> {
                final var rows = sectorRepository.search(q, f.provinceId(), f.districtId(), pageable);
                final Addresses a = addresses(Set.of(), ids(rows.getContent(), Sector::getDistrictId));
                yield PageResponseDto.from(rows, s -> toDto(s, a));
            }
            case SCHOOL -> {
                final var rows = schoolRepository.search(q, f.provinceId(), f.districtId(), f.sectorId(), pageable);
                final Addresses a = addresses(ids(rows.getContent(), School::getSectorId), Set.of());
                yield PageResponseDto.from(rows, s -> toDto(s, a));
            }
        };
    }

    /**
     * Active units for a picker or the level switcher. Bounded by construction: the 5 provinces,
     * the 30 districts (or a province's), the sectors of one district, or the schools of one
     * sector - never a national list of sectors or schools.
     */
    @Transactional(readOnly = true)
    public List<OrgOptionDto> lookup(final EOrgUnit level, final UUID parentId) {
        return switch (level) {
            case PROVINCE -> provinceRepository.findByStateOrderByName(EEntityState.ACTIVE).stream()
                    .map(p -> new OrgOptionDto(p.getId(), p.getCode(), p.getName())).toList();
            case DISTRICT -> (parentId == null
                    ? districtRepository.findByStateOrderByName(EEntityState.ACTIVE)
                    : districtRepository.findByProvinceIdAndStateOrderByName(parentId, EEntityState.ACTIVE))
                    .stream().map(d -> new OrgOptionDto(d.getId(), d.getCode(), d.getName())).toList();
            case SECTOR -> sectorRepository.findByDistrictIdAndStateOrderByName(requireParent(parentId, "district"),
                    EEntityState.ACTIVE).stream()
                    .map(s -> new OrgOptionDto(s.getId(), s.getCode(), s.getName())).toList();
            case SCHOOL -> schoolRepository.findBySectorIdAndStateOrderByName(requireParent(parentId, "sector"),
                    EEntityState.ACTIVE).stream()
                    .map(s -> new OrgOptionDto(s.getId(), s.getCode(), s.getName())).toList();
        };
    }

    @Transactional
    public OrgUnitDto create(final CurrentUserContext caller, final EOrgUnit level, final OrgUnitRequest request) {
        final OrgUnitDto dto = switch (requireEditable(level)) {
            case DISTRICT -> toDto(districtRepository.saveAndFlush(apply(new District(), request)));
            case SECTOR -> toDto(sectorRepository.saveAndFlush(apply(new Sector(), request)));
            default -> toDto(schoolRepository.saveAndFlush(apply(new School(), request)));
        };
        auditService.record(caller.userId(), level.name() + "_CREATED", table(level), dto.id(),
                dto.code() + " " + dto.name());
        viewAsScopeLookup.evictAll();
        return dto;
    }

    @Transactional
    public OrgUnitDto update(final CurrentUserContext caller, final EOrgUnit level, final UUID id,
            final OrgUnitRequest request) {
        final OrgUnitDto dto = switch (requireEditable(level)) {
            case DISTRICT -> toDto(districtRepository.saveAndFlush(apply(loadDistrict(id), request)));
            case SECTOR -> toDto(sectorRepository.saveAndFlush(apply(loadSector(id), request)));
            default -> toDto(schoolRepository.saveAndFlush(apply(loadSchool(id), request)));
        };
        auditService.record(caller.userId(), level.name() + "_UPDATED", table(level), id,
                dto.code() + " " + dto.name());
        viewAsScopeLookup.evictAll();
        return dto;
    }

    @Transactional
    public OrgUnitDto setActive(final CurrentUserContext caller, final EOrgUnit level, final UUID id,
            final boolean active) {
        final BaseEntity unit = switch (requireEditable(level)) {
            case DISTRICT -> loadDistrict(id);
            case SECTOR -> loadSector(id);
            default -> loadSchool(id);
        };
        if (!active) {
            refuseIfInUse(level, id);
        }
        unit.setState(active ? EEntityState.ACTIVE : EEntityState.INACTIVE);
        unit.touch();
        final OrgUnitDto dto = switch (level) {
            case DISTRICT -> toDto(districtRepository.saveAndFlush((District) unit));
            case SECTOR -> toDto(sectorRepository.saveAndFlush((Sector) unit));
            default -> toDto(schoolRepository.saveAndFlush((School) unit));
        };
        auditService.record(caller.userId(), level.name() + (active ? "_ACTIVATED" : "_DEACTIVATED"), table(level),
                id, null);
        viewAsScopeLookup.evictAll();
        return dto;
    }

    private void refuseIfInUse(final EOrgUnit level, final UUID id) {
        final boolean inUse = switch (level) {
            case DISTRICT -> sectorRepository.countByDistrictIdAndState(id, EEntityState.ACTIVE) > 0;
            case SECTOR -> schoolRepository.countBySectorIdAndState(id, EEntityState.ACTIVE) > 0;
            default -> userRepository.countByStateAndSchoolId(EEntityState.ACTIVE, id) > 0;
        };
        if (inUse) {
            throw new BusinessRuleException(switch (level) {
                case DISTRICT -> "This district still has active sectors. Deactivate them first.";
                case SECTOR -> "This sector still has active schools. Deactivate them first.";
                default -> "This school still has active accounts. Deactivate or move them first.";
            });
        }
    }

    // ------------------------------------------------------------------ writes

    private District apply(final District district, final OrgUnitRequest request) {
        final Province province = provinceRepository.findById(requireParent(request.parentId(), "province"))
                .filter(Province::isActive)
                .orElseThrow(() -> new BusinessRuleException("That province does not exist."));
        district.setProvinceId(province.getId());
        district.setCode(code(request));
        district.setName(name(request, 100));
        return district;
    }

    private Sector apply(final Sector sector, final OrgUnitRequest request) {
        final District district = districtRepository.findById(requireParent(request.parentId(), "district"))
                .filter(District::isActive)
                .orElseThrow(() -> new BusinessRuleException("That district does not exist or has been deactivated."));
        sector.setDistrictId(district.getId());
        sector.setCode(code(request));
        sector.setName(name(request, 100));
        return sector;
    }

    private School apply(final School school, final OrgUnitRequest request) {
        final Sector sector = sectorRepository.findById(requireParent(request.parentId(), "sector"))
                .filter(Sector::isActive)
                .orElseThrow(() -> new BusinessRuleException("That sector does not exist or has been deactivated."));
        school.setSectorId(sector.getId());
        school.setCode(code(request));
        school.setName(name(request, 150));
        return school;
    }

    // ------------------------------------------------------------------ addresses

    /** The units above a page of rows, loaded in three queries rather than three per row. */
    private record Addresses(Map<UUID, Province> provinces, Map<UUID, District> districts,
            Map<UUID, Sector> sectors) {
    }

    private Addresses addresses(final Collection<UUID> sectorIds, final Collection<UUID> districtIds) {
        final Map<UUID, Sector> sectors = byId(sectorRepository.findAllById(sectorIds));
        final Set<UUID> dIds = new HashSet<>(districtIds);
        sectors.values().forEach(s -> dIds.add(s.getDistrictId()));
        final Map<UUID, District> districts = byId(districtRepository.findAllById(dIds));
        final Map<UUID, Province> provinces = byId(provinceRepository.findAllById(
                districts.values().stream().map(District::getProvinceId).collect(Collectors.toSet())));
        return new Addresses(provinces, districts, sectors);
    }

    private OrgUnitDto toDto(final Province p) {
        return new OrgUnitDto(p.getId(), p.getCode(), p.getName(), null, null, null, null, null, null, p.isActive());
    }

    private OrgUnitDto toDto(final District d, final Addresses a) {
        final Province p = a.provinces().get(d.getProvinceId());
        return new OrgUnitDto(d.getId(), d.getCode(), d.getName(), d.getProvinceId(), nameOf(p), null, null, null,
                null, d.isActive());
    }

    private OrgUnitDto toDto(final Sector s, final Addresses a) {
        final District d = a.districts().get(s.getDistrictId());
        final Province p = d == null ? null : a.provinces().get(d.getProvinceId());
        return new OrgUnitDto(s.getId(), s.getCode(), s.getName(), p == null ? null : p.getId(), nameOf(p),
                s.getDistrictId(), d == null ? null : d.getName(), null, null, s.isActive());
    }

    private OrgUnitDto toDto(final School s, final Addresses a) {
        final Sector sec = a.sectors().get(s.getSectorId());
        final District d = sec == null ? null : a.districts().get(sec.getDistrictId());
        final Province p = d == null ? null : a.provinces().get(d.getProvinceId());
        return new OrgUnitDto(s.getId(), s.getCode(), s.getName(), p == null ? null : p.getId(), nameOf(p),
                d == null ? null : d.getId(), d == null ? null : d.getName(), s.getSectorId(),
                sec == null ? null : sec.getName(), s.isActive());
    }

    private OrgUnitDto toDto(final District d) {
        return toDto(d, addresses(Set.of(), Set.of(d.getId())));
    }

    private OrgUnitDto toDto(final Sector s) {
        return toDto(s, addresses(Set.of(), Set.of(s.getDistrictId())));
    }

    private OrgUnitDto toDto(final School s) {
        return toDto(s, addresses(Set.of(s.getSectorId()), Set.of()));
    }

    private static String nameOf(final Province p) {
        return p == null ? null : p.getName();
    }

    private static <E extends BaseEntity> Map<UUID, E> byId(final Collection<E> rows) {
        return rows.stream().collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
    }

    private static <E> Set<UUID> ids(final Collection<E> rows, final Function<E, UUID> id) {
        return rows.stream().map(id).collect(Collectors.toSet());
    }

    // ------------------------------------------------------------------ helpers

    private District loadDistrict(final UUID id) {
        return districtRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("District", "id", id));
    }

    private Sector loadSector(final UUID id) {
        return sectorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sector", "id", id));
    }

    private School loadSchool(final UUID id) {
        return schoolRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("School", "id", id));
    }

    private static EOrgUnit requireEditable(final EOrgUnit level) {
        if (level == EOrgUnit.PROVINCE) {
            throw new BusinessRuleException("Provinces are fixed by law and cannot be added or changed here.");
        }
        return level;
    }

    private static UUID requireParent(final UUID parentId, final String kind) {
        if (parentId == null) {
            throw new BusinessRuleException("Choose the " + kind + " first.");
        }
        return parentId;
    }

    private static String code(final OrgUnitRequest request) {
        return request.code().trim().toUpperCase();
    }

    private static String name(final OrgUnitRequest request, final int max) {
        final String name = request.name().trim();
        if (name.length() > max) {
            throw new BusinessRuleException("Use at most " + max + " characters for the name.");
        }
        return name;
    }

    private static String table(final EOrgUnit level) {
        return level.name().toLowerCase();
    }
}
