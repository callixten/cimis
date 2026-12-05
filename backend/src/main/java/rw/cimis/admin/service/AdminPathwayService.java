package rw.cimis.admin.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.EducationLevel;
import rw.cimis.academic.repository.EducationLevelRepository;
import rw.cimis.admin.dto.CombinationDto;
import rw.cimis.admin.dto.CombinationRequest;
import rw.cimis.admin.dto.PathwayDto;
import rw.cimis.admin.dto.PathwayRequest;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.BaseEntity;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.curriculum.domain.Combination;
import rw.cimis.curriculum.domain.Pathway;
import rw.cimis.curriculum.repository.CombinationRepository;
import rw.cimis.curriculum.repository.PathwayRepository;
import rw.cimis.security.model.CurrentUserContext;

/**
 * The national catalogue of pathways and the combinations (or trades) under them. Schools pick
 * from it the ones they offer; it is owned by the national and system administrators.
 *
 * <p>Lists are bounded by construction: a handful of pathways and a few dozen combinations.
 * Rows are deactivated, never deleted: classes and syllabi point at combinations.
 */
@Service
@RequiredArgsConstructor
public class AdminPathwayService {

    private final PathwayRepository pathwayRepository;
    private final CombinationRepository combinationRepository;
    private final EducationLevelRepository levelRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<PathwayDto> pathways() {
        final Map<UUID, Long> counts = combinationRepository.findAll().stream()
                .collect(Collectors.groupingBy(Combination::getPathwayId, Collectors.counting()));
        final Map<UUID, EducationLevel> levels = levels();
        return pathwayRepository.findAll().stream()
                .sorted(Comparator.comparing((Pathway p) -> levels.get(p.getLevelId()).getSortOrder())
                        .thenComparing(Pathway::getSortOrder).thenComparing(Pathway::getName))
                .map(p -> new PathwayDto(p.getId(), p.getCode(), p.getName(), p.getLevelId(),
                        levels.get(p.getLevelId()).getName(), p.getSortOrder(), counts.getOrDefault(p.getId(), 0L),
                        p.isActive()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CombinationDto> combinations(final UUID pathwayId) {
        final Map<UUID, Pathway> pathways = pathwayRepository.findAll().stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        final List<Combination> rows = pathwayId == null ? combinationRepository.findAllByOrderByCodeAsc()
                : combinationRepository.findByPathwayIdOrderByCodeAsc(pathwayId);
        final Map<UUID, EducationLevel> levels = levels();
        return rows.stream().map(c -> toDto(c, pathways.get(c.getPathwayId()), levels)).toList();
    }

    @Transactional
    public PathwayDto savePathway(final CurrentUserContext caller, final UUID id, final PathwayRequest r) {
        final Pathway pathway = id == null ? new Pathway() : load(pathwayRepository.findById(id), "Pathway", id);
        final EducationLevel level = levelRepository.findById(r.levelId())
                .orElseThrow(() -> new ResourceNotFoundException("Level", "id", r.levelId()));
        if (!level.usesCombinations()) {
            throw new BusinessRuleException(level.getName() + " classes do not follow combinations. Turn on "
                    + "combinations for this level under Levels first.");
        }
        if (!level.isActive() && !level.getId().equals(pathway.getLevelId())) {
            throw new BusinessRuleException(level.getName() + " has been retired. Choose an active level.");
        }
        if (id != null && !level.getId().equals(pathway.getLevelId())
                && !combinationRepository.findByPathwayIdOrderByCodeAsc(id).isEmpty()) {
            throw new BusinessRuleException("This pathway already has combinations, so its level cannot change. "
                    + "Create a new pathway instead.");
        }
        pathway.setCode(r.code().trim().toUpperCase());
        pathway.setName(r.name().trim());
        pathway.setLevelId(level.getId());
        pathway.setSortOrder(r.sortOrder());
        pathwayRepository.saveAndFlush(pathway);
        audit(caller, id, "PATHWAY", "pathway", pathway.getId(), pathway.getCode());
        return pathways().stream().filter(p -> p.id().equals(pathway.getId())).findFirst().orElseThrow();
    }

    @Transactional
    public CombinationDto saveCombination(final CurrentUserContext caller, final UUID id, final CombinationRequest r) {
        final Pathway pathway = load(pathwayRepository.findById(r.pathwayId()), "Pathway", r.pathwayId());
        final Combination combination = id == null ? new Combination()
                : load(combinationRepository.findById(id), "Combination", id);
        if (id != null && !combination.getPathwayId().equals(pathway.getId())) {
            throw new BusinessRuleException("A combination keeps its pathway. Create a new combination instead.");
        }
        combination.setPathwayId(pathway.getId());
        combination.setCode(r.code().trim().toUpperCase());
        combination.setName(r.name().trim());
        combinationRepository.saveAndFlush(combination);
        audit(caller, id, "COMBINATION", "combination", combination.getId(), combination.getCode());
        return toDto(combination, pathway, levels());
    }

    /** Archives or restores a pathway or combination. Schools keep what they offer; new picks need it active. */
    @Transactional
    public void setActive(final CurrentUserContext caller, final boolean pathway, final UUID id, final boolean active) {
        final BaseEntity row = pathway ? load(pathwayRepository.findById(id), "Pathway", id)
                : load(combinationRepository.findById(id), "Combination", id);
        row.setState(active ? EEntityState.ACTIVE : EEntityState.INACTIVE);
        row.touch();
        final String table = pathway ? "pathway" : "combination";
        auditService.record(caller.userId(), table.toUpperCase() + (active ? "_ACTIVATED" : "_DEACTIVATED"), table,
                id, null);
    }

    private static CombinationDto toDto(final Combination c, final Pathway p, final Map<UUID, EducationLevel> levels) {
        final EducationLevel level = p == null ? null : levels.get(p.getLevelId());
        return new CombinationDto(c.getId(), c.getPathwayId(), p == null ? null : p.getName(),
                level == null ? null : level.getId(), level == null ? null : level.getName(), c.getCode(), c.getName(),
                c.isActive());
    }

    private Map<UUID, EducationLevel> levels() {
        return levelRepository.findAll().stream().collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
    }

    private void audit(final CurrentUserContext caller, final UUID existingId, final String action,
            final String table, final UUID rowId, final String detail) {
        auditService.record(caller.userId(), action + (existingId == null ? "_CREATED" : "_UPDATED"), table, rowId,
                detail);
    }

    private static <T> T load(final Optional<T> row, final String what, final UUID id) {
        return row.orElseThrow(() -> new ResourceNotFoundException(what, "id", id));
    }
}
