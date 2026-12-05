package rw.cimis.school.service;

import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.EducationLevel;
import rw.cimis.academic.repository.ClassGroupRepository;
import rw.cimis.academic.repository.EducationLevelRepository;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.BaseEntity;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.organization.domain.District;
import rw.cimis.organization.domain.School;
import rw.cimis.organization.domain.Sector;
import rw.cimis.organization.repository.DistrictRepository;
import rw.cimis.organization.repository.ProvinceRepository;
import rw.cimis.organization.repository.SchoolRepository;
import rw.cimis.organization.repository.SectorRepository;
import rw.cimis.school.domain.SchoolLogo;
import rw.cimis.school.dto.SchoolProfileDto;
import rw.cimis.school.dto.SchoolProfileRequest;
import rw.cimis.school.repository.SchoolCombinationRepository;
import rw.cimis.school.repository.SchoolLogoRepository;
import rw.cimis.security.domain.EStaffPosition;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.repository.AppUserRepository;
import rw.cimis.school.dto.LogoImage;

/**
 * The school profile a Head Teacher keeps: name, contacts, ownership, levels offered, motto and
 * logo. Code and location belong to the administrator who created the school and stay read-only.
 */
@Service
@RequiredArgsConstructor
public class SchoolProfileService {

    private static final Set<String> LOGO_TYPES = Set.of("image/png", "image/jpeg");
    private static final int MAX_LOGO_BYTES = 512 * 1024;

    private final SchoolContext context;
    private final SchoolRepository schoolRepository;
    private final SectorRepository sectorRepository;
    private final DistrictRepository districtRepository;
    private final ProvinceRepository provinceRepository;
    private final SchoolLogoRepository logoRepository;
    private final AppUserRepository userRepository;
    private final EducationLevelRepository levelRepository;
    private final ClassGroupRepository classRepository;
    private final SchoolCombinationRepository offerRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public SchoolProfileDto get(final CurrentUserContext caller) {
        return view(load(context.schoolOf(caller)));
    }

    @Transactional
    public SchoolProfileDto update(final CurrentUserContext caller, final SchoolProfileRequest request) {
        final School school = load(context.schoolOf(caller));
        school.setName(request.name().trim());
        school.setPhone(blankToNull(request.phone()));
        school.setEmail(blankToNull(request.email()));
        school.setPoBox(blankToNull(request.poBox()));
        school.setMotto(blankToNull(request.motto()));
        school.setOwnership(request.ownership());
        school.setLevelIds(levels(school, request.levelIds() == null ? Set.of() : request.levelIds()));
        schoolRepository.saveAndFlush(school);
        auditService.record(caller.userId(), "SCHOOL_PROFILE_UPDATED", "school", school.getId(), null);
        return view(school);
    }

    @Transactional(readOnly = true)
    public Optional<LogoImage> logo(final CurrentUserContext caller) {
        return logoRepository.findById(context.schoolOf(caller))
                .map(l -> new LogoImage(l.getContentType(), l.getData()));
    }

    @Transactional
    public void saveLogo(final CurrentUserContext caller, final String contentType, final byte[] data) {
        final UUID schoolId = context.schoolOf(caller);
        if (contentType == null || !LOGO_TYPES.contains(contentType.toLowerCase())) {
            throw new BusinessRuleException("Upload the logo as a PNG or JPEG image.");
        }
        if (data == null || data.length == 0) {
            throw new BusinessRuleException("Choose an image file to upload.");
        }
        if (data.length > MAX_LOGO_BYTES) {
            throw new BusinessRuleException("The logo must be at most 512 KB. Use a smaller image.");
        }
        final SchoolLogo logo = logoRepository.findById(schoolId).orElseGet(SchoolLogo::new);
        logo.setSchoolId(schoolId);
        logo.setContentType(contentType.toLowerCase());
        logo.setSizeBytes(data.length);
        logo.setData(data);
        logo.setUpdatedAt(OffsetDateTime.now());
        logo.setUpdatedBy(caller.userId());
        logoRepository.saveAndFlush(logo);
        auditService.record(caller.userId(), "SCHOOL_LOGO_UPDATED", "school", schoolId, data.length + " bytes");
    }

    @Transactional
    public void deleteLogo(final CurrentUserContext caller) {
        final UUID schoolId = context.schoolOf(caller);
        if (logoRepository.existsById(schoolId)) {
            logoRepository.deleteById(schoolId);
            auditService.record(caller.userId(), "SCHOOL_LOGO_REMOVED", "school", schoolId, null);
        }
    }

    private SchoolProfileDto view(final School school) {
        final Sector sector = sectorRepository.findById(school.getSectorId()).orElse(null);
        final District district = sector == null ? null : districtRepository.findById(sector.getDistrictId()).orElse(null);
        final String province = district == null ? null
                : provinceRepository.findById(district.getProvinceId()).map(p -> p.getName()).orElse(null);
        final var leaders = userRepository.findBySchoolIdAndStateAndPositionInOrderByFullNameAsc(school.getId(),
                EEntityState.ACTIVE, EnumSet.of(EStaffPosition.HEAD_TEACHER, EStaffPosition.DOS)).stream()
                .sorted((a, b) -> Integer.compare(a.getPosition().ordinal(), b.getPosition().ordinal()))
                .map(u -> new SchoolProfileDto.LeaderDto(u.getId(), u.getPosition().name(),
                        u.getPosition().getLabel(), u.getFullName(), u.getPhone(), u.getEmail()))
                .toList();
        return new SchoolProfileDto(school.getId(), school.getCode(), school.getName(), province,
                district == null ? null : district.getName(), sector == null ? null : sector.getName(),
                school.getPhone(), school.getEmail(), school.getPoBox(), school.getMotto(), school.getOwnership(),
                new HashSet<>(school.getLevelIds()),
                levelRepository.findAllByOrderBySortOrderAscNameAsc().stream()
                        .filter(l -> school.getLevelIds().contains(l.getId())).map(EducationLevel::getName).toList(),
                logoRepository.existsById(school.getId()), leaders);
    }

    /**
     * The new set of levels offered. A level added must be active; a level dropped must have no
     * active class and no offered combination left at the school.
     */
    private Set<UUID> levels(final School school, final Set<UUID> wanted) {
        final Map<UUID, EducationLevel> all = levelRepository.findAll().stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        for (final UUID id : wanted) {
            final EducationLevel level = all.get(id);
            if (level == null || (!level.isActive() && !school.getLevelIds().contains(id))) {
                throw new BusinessRuleException("One of the chosen levels does not exist or has been retired.");
            }
        }
        for (final UUID dropped : school.getLevelIds()) {
            if (wanted.contains(dropped)) {
                continue;
            }
            final String name = all.containsKey(dropped) ? all.get(dropped).getName() : "that level";
            if (classRepository.countActiveAtLevel(school.getId(), dropped) > 0) {
                throw new BusinessRuleException("Your school still has active " + name + " classes. Deactivate them "
                        + "before removing " + name + ".");
            }
            if (offerRepository.countOfferedAtLevel(school.getId(), dropped) > 0) {
                throw new BusinessRuleException("Your school still offers " + name + " combinations. Remove them "
                        + "under Combinations & pathways before removing " + name + ".");
            }
        }
        return new HashSet<>(wanted);
    }

    private School load(final UUID schoolId) {
        return schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", schoolId));
    }

    private static String blankToNull(final String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
