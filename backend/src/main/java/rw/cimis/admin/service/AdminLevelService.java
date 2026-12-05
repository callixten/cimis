package rw.cimis.admin.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.EducationLevel;
import rw.cimis.academic.domain.Grade;
import rw.cimis.academic.repository.ClassGroupRepository;
import rw.cimis.academic.repository.EducationLevelRepository;
import rw.cimis.academic.repository.GradeRepository;
import rw.cimis.admin.dto.LevelDto;
import rw.cimis.admin.dto.LevelRequest;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.curriculum.domain.Pathway;
import rw.cimis.curriculum.repository.PathwayRepository;
import rw.cimis.security.model.CurrentUserContext;

/**
 * Education levels (Nursery, Primary, O-Level, A-Level, TVET...). Grades and pathways belong to
 * one, schools offer some, and a level with combinations makes each of its classes follow one.
 *
 * <p>Bounded by construction: a handful of levels. Rows are deactivated, never deleted.
 */
@Service
@RequiredArgsConstructor
public class AdminLevelService {

    private final EducationLevelRepository levelRepository;
    private final GradeRepository gradeRepository;
    private final PathwayRepository pathwayRepository;
    private final ClassGroupRepository classRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<LevelDto> levels() {
        final Map<UUID, Long> grades = gradeRepository.findAll().stream()
                .collect(Collectors.groupingBy(Grade::getLevelId, Collectors.counting()));
        final Map<UUID, Long> pathways = pathwayRepository.findAll().stream()
                .collect(Collectors.groupingBy(Pathway::getLevelId, Collectors.counting()));
        final Map<UUID, Long> schools = levelRepository.countSchoolsPerLevel().stream()
                .collect(Collectors.toMap(EducationLevelRepository.LevelCount::getLevelId,
                        EducationLevelRepository.LevelCount::getTotal));
        return levelRepository.findAllByOrderBySortOrderAscNameAsc().stream()
                .map(l -> new LevelDto(l.getId(), l.getCode(), l.getName(), l.getSortOrder(), l.usesCombinations(),
                        grades.getOrDefault(l.getId(), 0L), pathways.getOrDefault(l.getId(), 0L),
                        schools.getOrDefault(l.getId(), 0L), l.isActive()))
                .toList();
    }

    @Transactional
    public LevelDto save(final CurrentUserContext caller, final UUID id, final LevelRequest r) {
        final EducationLevel level = id == null ? new EducationLevel() : load(id);
        if (id != null && level.usesCombinations() != r.hasCombinations()
                && classRepository.countActiveAtLevelEverywhere(id) > 0) {
            throw new BusinessRuleException("Schools already have active " + level.getName() + " classes, so whether "
                    + "they follow a combination cannot change now. Create a new level instead.");
        }
        level.setCode(r.code().trim().toUpperCase());
        level.setName(r.name().trim());
        level.setSortOrder(r.sortOrder());
        level.setHasCombinations(r.hasCombinations());
        levelRepository.saveAndFlush(level);
        auditService.record(caller.userId(), "EDUCATION_LEVEL" + (id == null ? "_CREATED" : "_UPDATED"),
                "education_level", level.getId(), level.getCode());
        return levels().stream().filter(l -> l.id().equals(level.getId())).findFirst().orElseThrow();
    }

    /** A level still holding active grades or pathways cannot be retired. */
    @Transactional
    public void setActive(final CurrentUserContext caller, final UUID id, final boolean active) {
        final EducationLevel level = load(id);
        if (!active) {
            final boolean grades = gradeRepository.findAll().stream()
                    .anyMatch(g -> id.equals(g.getLevelId()) && g.isActive());
            final boolean pathways = pathwayRepository.findAll().stream()
                    .anyMatch(p -> id.equals(p.getLevelId()) && p.isActive());
            if (grades || pathways) {
                throw new BusinessRuleException(level.getName() + " still has active " + (grades ? "grades" : "pathways")
                        + ". Deactivate them before retiring the level.");
            }
        }
        level.setState(active ? EEntityState.ACTIVE : EEntityState.INACTIVE);
        level.touch();
        auditService.record(caller.userId(), "EDUCATION_LEVEL" + (active ? "_ACTIVATED" : "_DEACTIVATED"),
                "education_level", id, null);
    }

    private EducationLevel load(final UUID id) {
        return levelRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Level", "id", id));
    }
}
