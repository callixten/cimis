package rw.cimis.school.service;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.domain.EducationLevel;
import rw.cimis.academic.domain.Grade;
import rw.cimis.academic.repository.AcademicYearRepository;
import rw.cimis.academic.repository.ClassGroupRepository;
import rw.cimis.academic.repository.EducationLevelRepository;
import rw.cimis.academic.repository.GradeRepository;
import rw.cimis.common.domain.BaseEntity;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.curriculum.domain.Combination;
import rw.cimis.curriculum.domain.Pathway;
import rw.cimis.curriculum.repository.CombinationRepository;
import rw.cimis.curriculum.repository.PathwayRepository;
import rw.cimis.school.domain.SchoolCombination;
import rw.cimis.school.dto.SchoolLookupsDto;
import rw.cimis.school.dto.SchoolLookupsDto.CombinationOption;
import rw.cimis.school.dto.SchoolLookupsDto.GradeOption;
import rw.cimis.school.dto.SchoolLookupsDto.LevelOption;
import rw.cimis.school.dto.SchoolLookupsDto.Option;
import rw.cimis.school.dto.SchoolSummaryDto;
import rw.cimis.school.repository.SchoolCombinationRepository;
import rw.cimis.school.repository.StudentRepository;
import rw.cimis.security.domain.EStaffPosition;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.repository.AppUserRepository;

/** Picker data and dashboard counts for the caller's school. */
@Service
@RequiredArgsConstructor
public class SchoolLookupService {

    private final SchoolContext context;
    private final AcademicYearRepository yearRepository;
    private final GradeRepository gradeRepository;
    private final ClassGroupRepository classRepository;
    private final StudentRepository studentRepository;
    private final AppUserRepository userRepository;
    private final SchoolAssignmentService assignmentService;
    private final PathwayRepository pathwayRepository;
    private final EducationLevelRepository levelRepository;
    private final CombinationRepository combinationRepository;
    private final SchoolCombinationRepository offerRepository;

    /** Bounded by construction: years, grades, one school's active staff and its combinations. */
    @Transactional(readOnly = true)
    public SchoolLookupsDto lookups(final CurrentUserContext caller) {
        final UUID schoolId = context.schoolOf(caller);
        return new SchoolLookupsDto(context.currentYear().getId(),
                yearRepository.findAllByOrderByStartDateDesc().stream().filter(AcademicYear::isActive)
                        .map(y -> new Option(y.getId(), y.getName(), y.getName())).toList(),
                levelRepository.findAllByOrderBySortOrderAscNameAsc().stream().filter(EducationLevel::isActive)
                        .map(l -> new LevelOption(l.getId(), l.getCode(), l.getName(), l.usesCombinations())).toList(),
                gradeRepository.findAllByOrderBySortOrderAscCodeAsc().stream().filter(Grade::isActive)
                        .map(g -> new GradeOption(g.getId(), g.getCode(), g.getName(), g.getLevelId()))
                        .toList(),
                userRepository.findBySchoolIdAndStateAndPositionInOrderByFullNameAsc(schoolId, EEntityState.ACTIVE,
                        EnumSet.allOf(EStaffPosition.class)).stream()
                        .map(u -> new Option(u.getId(), u.getPosition().getLabel(), u.getFullName())).toList(),
                offeredCombinations(schoolId));
    }

    /** Bounded by construction: the combinations one school offers. */
    private List<CombinationOption> offeredCombinations(final UUID schoolId) {
        final Map<UUID, Pathway> pathways = pathwayRepository.findAll().stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        final List<UUID> ids = offerRepository.findBySchoolIdAndState(schoolId, EEntityState.ACTIVE).stream()
                .map(SchoolCombination::getCombinationId).toList();
        return combinationRepository.findAllById(ids).stream()
                .sorted(Comparator.comparing(Combination::getCode))
                .map(c -> {
                    final Pathway p = pathways.get(c.getPathwayId());
                    return new CombinationOption(c.getId(), c.getCode(), c.getName(), p.getName(), p.getLevelId());
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public SchoolSummaryDto summary(final CurrentUserContext caller) {
        final UUID schoolId = context.schoolOf(caller);
        final long teachers = userRepository.findBySchoolIdAndStateAndPositionInOrderByFullNameAsc(schoolId,
                EEntityState.ACTIVE, EnumSet.of(EStaffPosition.TEACHER, EStaffPosition.DOS)).size();
        return new SchoolSummaryDto(teachers,
                classRepository.countBySchoolIdAndAcademicYearIdAndState(schoolId, context.currentYear().getId(),
                        EEntityState.ACTIVE),
                studentRepository.countBySchoolIdAndState(schoolId, EEntityState.ACTIVE),
                assignmentService.unassignedCount(caller));
    }
}
