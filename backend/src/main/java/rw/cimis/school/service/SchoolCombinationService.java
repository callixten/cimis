package rw.cimis.school.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.ClassGroup;
import rw.cimis.academic.domain.EducationLevel;
import rw.cimis.academic.repository.ClassGroupRepository;
import rw.cimis.academic.repository.EducationLevelRepository;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.BaseEntity;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ConflictException;
import rw.cimis.curriculum.domain.Combination;
import rw.cimis.curriculum.domain.Pathway;
import rw.cimis.curriculum.repository.CombinationRepository;
import rw.cimis.curriculum.repository.PathwayRepository;
import rw.cimis.organization.domain.School;
import rw.cimis.organization.repository.SchoolRepository;
import rw.cimis.school.domain.SchoolCombination;
import rw.cimis.school.dto.SchoolCombinationsDto;
import rw.cimis.school.dto.SchoolCombinationsDto.CombinationItem;
import rw.cimis.school.dto.SchoolCombinationsDto.LevelGroup;
import rw.cimis.school.dto.SchoolCombinationsDto.PathwayGroup;
import rw.cimis.school.repository.SchoolCombinationRepository;
import rw.cimis.security.model.CurrentUserContext;

/**
 * The combinations (and TVET trades) the caller's school offers, picked from the national
 * catalogue that administrators maintain. A class at A-Level or TVET must follow one of them.
 */
@Service
@RequiredArgsConstructor
public class SchoolCombinationService {

    private final SchoolContext context;
    private final SchoolRepository schoolRepository;
    private final PathwayRepository pathwayRepository;
    private final CombinationRepository combinationRepository;
    private final SchoolCombinationRepository offerRepository;
    private final ClassGroupRepository classRepository;
    private final EducationLevelRepository levelRepository;
    private final AuditService auditService;

    /**
     * Bounded by construction: the national catalogue (a handful of pathways, a few dozen
     * combinations). Retired entries are shown only while the school still offers them.
     */
    @Transactional(readOnly = true)
    public SchoolCombinationsDto get(final CurrentUserContext caller) {
        final UUID schoolId = context.schoolOf(caller);
        final School school = schoolRepository.findById(schoolId).orElseThrow();
        final Set<UUID> offered = offeredIds(schoolId);
        final Map<UUID, Long> classCounts = new HashMap<>();
        for (final UUID id : offered) {
            classCounts.put(id, (long) classRepository
                    .findBySchoolIdAndCombinationIdAndState(schoolId, id, EEntityState.ACTIVE).size());
        }
        final Map<UUID, List<Combination>> byPathway = combinationRepository.findAllByOrderByCodeAsc().stream()
                .filter(c -> c.isActive() || offered.contains(c.getId()))
                .collect(Collectors.groupingBy(Combination::getPathwayId));

        final Map<UUID, List<PathwayGroup>> byLevel = new HashMap<>();
        for (final Pathway p : pathwayRepository.findAllByOrderBySortOrderAscNameAsc()) {
            final List<CombinationItem> items = byPathway.getOrDefault(p.getId(), List.of()).stream()
                    .map(c -> new CombinationItem(c.getId(), c.getCode(), c.getName(), offered.contains(c.getId()),
                            classCounts.getOrDefault(c.getId(), 0L)))
                    .toList();
            if (p.isActive() || items.stream().anyMatch(CombinationItem::offered)) {
                byLevel.computeIfAbsent(p.getLevelId(), l -> new ArrayList<>())
                        .add(new PathwayGroup(p.getId(), p.getCode(), p.getName(), items));
            }
        }
        return new SchoolCombinationsDto(levelRepository.findAllByOrderBySortOrderAscNameAsc().stream()
                .filter(l -> byLevel.containsKey(l.getId()))
                .map(l -> new LevelGroup(l.getId(), l.getName(), school.getLevelIds().contains(l.getId()),
                        byLevel.get(l.getId())))
                .toList());
    }

    /** Replaces the school's offer: adds what is new, archives what was dropped. */
    @Transactional
    public SchoolCombinationsDto save(final CurrentUserContext caller, final List<UUID> combinationIds) {
        final UUID schoolId = context.schoolOf(caller);
        final School school = schoolRepository.findById(schoolId).orElseThrow();
        final Set<UUID> wanted = new HashSet<>(combinationIds);
        final List<SchoolCombination> current = offerRepository.findBySchoolIdAndState(schoolId, EEntityState.ACTIVE);
        final Set<UUID> have = current.stream().map(SchoolCombination::getCombinationId).collect(Collectors.toSet());

        final Map<UUID, Combination> combinations = combinationRepository.findAllById(wanted).stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        final Map<UUID, Pathway> pathways = pathwayRepository.findAll().stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        for (final UUID id : wanted) {
            if (have.contains(id)) {
                continue;
            }
            final Combination c = combinations.get(id);
            if (c == null || !c.isActive()) {
                throw new BusinessRuleException("One of the chosen combinations does not exist or has been retired.");
            }
            final UUID levelId = pathways.get(c.getPathwayId()).getLevelId();
            if (!school.getLevelIds().contains(levelId)) {
                final String level = levelRepository.findById(levelId).map(EducationLevel::getName).orElse("its level");
                throw new BusinessRuleException("Your school does not offer " + level + ", so it cannot offer "
                        + c.getCode() + ". Tick " + level + " in the school profile first.");
            }
        }

        final List<String> blocked = new ArrayList<>();
        for (final SchoolCombination row : current) {
            if (wanted.contains(row.getCombinationId())) {
                continue;
            }
            final List<ClassGroup> using = classRepository.findBySchoolIdAndCombinationIdAndState(schoolId,
                    row.getCombinationId(), EEntityState.ACTIVE);
            if (!using.isEmpty()) {
                blocked.addAll(using.stream().map(ClassGroup::getName).toList());
                continue;
            }
            row.setState(EEntityState.INACTIVE);
            offerRepository.save(row);
        }
        if (!blocked.isEmpty()) {
            throw new ConflictException("These classes still follow a combination you removed: "
                    + String.join(", ", blocked) + ". Deactivate them or keep the combination.");
        }
        for (final UUID id : wanted) {
            if (!have.contains(id)) {
                final SchoolCombination row = new SchoolCombination();
                row.setSchoolId(schoolId);
                row.setCombinationId(id);
                offerRepository.save(row);
            }
        }
        offerRepository.flush();
        auditService.record(caller.userId(), "SCHOOL_COMBINATIONS_UPDATED", "school", schoolId,
                wanted.stream().map(id -> combinations.get(id).getCode()).sorted().collect(Collectors.joining(",")));
        return get(caller);
    }

    private Set<UUID> offeredIds(final UUID schoolId) {
        return offerRepository.findBySchoolIdAndState(schoolId, EEntityState.ACTIVE).stream()
                .map(SchoolCombination::getCombinationId).collect(Collectors.toSet());
    }

}
