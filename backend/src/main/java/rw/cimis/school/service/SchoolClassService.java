package rw.cimis.school.service;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.domain.ClassGroup;
import rw.cimis.academic.domain.EducationLevel;
import rw.cimis.academic.domain.Grade;
import rw.cimis.academic.repository.ClassGroupRepository;
import rw.cimis.academic.repository.GradeRepository;
import rw.cimis.assignment.repository.TeachingAssignmentRepository;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.curriculum.domain.Combination;
import rw.cimis.curriculum.service.CombinationRules;
import rw.cimis.school.dto.ClassDto;
import rw.cimis.school.dto.ClassRequest;
import rw.cimis.school.dto.CopyResultDto;
import rw.cimis.school.repository.SchoolCombinationRepository;
import rw.cimis.school.repository.StudentEnrollmentRepository;
import rw.cimis.security.model.CurrentUserContext;

/** The classes (streams) of the caller's school, one academic year at a time. */
@Service
@RequiredArgsConstructor
public class SchoolClassService {

    private final SchoolContext context;
    private final ClassGroupRepository classRepository;
    private final GradeRepository gradeRepository;
    private final TeachingAssignmentRepository assignmentRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final SchoolCombinationRepository offerRepository;
    private final CombinationRules combinationRules;
    private final AuditService auditService;

    /** Bounded by construction: one school's classes in one year. */
    @Transactional(readOnly = true)
    public List<ClassDto> list(final CurrentUserContext caller, final UUID academicYearId) {
        return classRepository.findViews(context.schoolOf(caller), context.yearOrSelected(academicYearId)).stream()
                .map(v -> new ClassDto(v.getId(), v.getName(), v.getAcademicYearId(), v.getGradeId(), v.getGradeCode(),
                        v.getGradeName(), v.getLevelId(), v.getLevelName(), v.getCombinationId(),
                        v.getCombinationCode(), v.getCombinationName(), v.getStudents(), v.getAssignments(),
                        "ACTIVE".equals(v.getState())))
                .toList();
    }

    @Transactional
    public ClassDto create(final CurrentUserContext caller, final ClassRequest request) {
        final ClassGroup group = new ClassGroup();
        group.setSchoolId(context.schoolOf(caller));
        apply(group, request, context.yearOrSelected(request.academicYearId()));
        classRepository.saveAndFlush(group);
        auditService.record(caller.userId(), "CLASS_CREATED", "class_group", group.getId(), group.getName());
        return view(caller, group);
    }

    @Transactional
    public ClassDto update(final CurrentUserContext caller, final UUID id, final ClassRequest request) {
        final ClassGroup group = context.requireClass(context.schoolOf(caller), id);
        final UUID yearId = request.academicYearId() == null ? group.getAcademicYearId()
                : context.requireYear(request.academicYearId()).getId();
        final boolean moves = !group.getGradeId().equals(request.gradeId())
                || !group.getAcademicYearId().equals(yearId)
                || !Objects.equals(group.getCombinationId(), request.combinationId());
        if (moves && inUse(id)) {
            throw new BusinessRuleException("This class already has students or courses allocated, so its grade, "
                    + "combination and year cannot change. Create a new class instead.");
        }
        apply(group, request, yearId);
        classRepository.saveAndFlush(group);
        auditService.record(caller.userId(), "CLASS_UPDATED", "class_group", id, group.getName());
        return view(caller, group);
    }

    @Transactional
    public ClassDto setActive(final CurrentUserContext caller, final UUID id, final boolean active) {
        final ClassGroup group = context.requireClass(context.schoolOf(caller), id);
        if (!active && inUse(id)) {
            throw new BusinessRuleException("Move its students and remove its course allocations before "
                    + "deactivating this class.");
        }
        group.setState(active ? EEntityState.ACTIVE : EEntityState.INACTIVE);
        classRepository.saveAndFlush(group);
        auditService.record(caller.userId(), active ? "CLASS_ACTIVATED" : "CLASS_DEACTIVATED", "class_group", id, null);
        return view(caller, group);
    }

    /**
     * Brings the previous year's active classes into the selected year with the same grade, name
     * and combination, ready to edit. A class whose name is already used this year, whose grade
     * was retired or whose combination the school no longer offers is skipped.
     */
    @Transactional
    public CopyResultDto copyFromLastYear(final CurrentUserContext caller) {
        final UUID schoolId = context.schoolOf(caller);
        final AcademicYear target = context.selectedYear();
        final AcademicYear source = context.previousYear(target);
        final Set<String> taken = classRepository.findViews(schoolId, target.getId()).stream()
                .map(v -> v.getName().trim().toLowerCase()).collect(Collectors.toCollection(HashSet::new));
        int copied = 0;
        int skipped = 0;
        for (final ClassGroupRepository.ClassView old : classRepository.findViews(schoolId, source.getId())) {
            if (!"ACTIVE".equals(old.getState())) {
                continue;
            }
            if (!taken.add(old.getName().trim().toLowerCase()) || !copyable(schoolId, old)) {
                skipped++;
                continue;
            }
            final ClassGroup group = new ClassGroup();
            group.setSchoolId(schoolId);
            group.setAcademicYearId(target.getId());
            group.setGradeId(old.getGradeId());
            group.setName(old.getName());
            group.setCombinationId(old.getCombinationId());
            classRepository.save(group);
            copied++;
        }
        classRepository.flush();
        auditService.record(caller.userId(), "CLASSES_COPIED", "academic_year", target.getId(),
                copied + " class(es) from " + source.getName() + ", " + skipped + " skipped");
        return new CopyResultDto(source.getName(), target.getName(), copied, skipped);
    }

    private boolean copyable(final UUID schoolId, final ClassGroupRepository.ClassView old) {
        final boolean gradeActive = gradeRepository.findById(old.getGradeId()).filter(Grade::isActive).isPresent();
        return gradeActive && (old.getCombinationId() == null || offerRepository
                .existsBySchoolIdAndCombinationIdAndState(schoolId, old.getCombinationId(), EEntityState.ACTIVE));
    }

    private void apply(final ClassGroup group, final ClassRequest request, final UUID yearId) {
        final Grade grade = gradeRepository.findById(request.gradeId()).filter(Grade::isActive)
                .orElseThrow(() -> new BusinessRuleException("That grade does not exist or has been retired."));
        group.setAcademicYearId(yearId);
        group.setGradeId(grade.getId());
        group.setName(request.name().trim());
        group.setCombinationId(combinationFor(group.getSchoolId(), grade, request.combinationId()));
    }

    /** Classes at a level with combinations follow one the school offers; other levels have none. */
    private UUID combinationFor(final UUID schoolId, final Grade grade, final UUID combinationId) {
        final EducationLevel level = combinationRules.levelOf(grade);
        if (level.usesCombinations() && combinationId == null) {
            throw new BusinessRuleException("Choose the combination this " + level.getName() + " class follows.");
        }
        final Combination combination = combinationRules.requireFits(combinationId, grade);
        if (combination != null && !offerRepository.existsBySchoolIdAndCombinationIdAndState(schoolId,
                combination.getId(), EEntityState.ACTIVE)) {
            throw new BusinessRuleException("Your school does not offer " + combination.getCode()
                    + ". Add it under Combinations & pathways first.");
        }
        return combinationId;
    }

    private boolean inUse(final UUID classGroupId) {
        return assignmentRepository.countByClassGroupIdAndState(classGroupId, EEntityState.ACTIVE) > 0
                || enrollmentRepository.countByClassGroupIdAndState(classGroupId, EEntityState.ACTIVE) > 0;
    }

    private ClassDto view(final CurrentUserContext caller, final ClassGroup group) {
        return list(caller, group.getAcademicYearId()).stream().filter(c -> c.id().equals(group.getId())).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", group.getId()));
    }
}
