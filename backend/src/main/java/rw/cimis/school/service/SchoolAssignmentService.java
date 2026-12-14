package rw.cimis.school.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.ClassGroup;
import rw.cimis.academic.repository.ClassGroupRepository;
import rw.cimis.assignment.domain.TeachingAssignment;
import rw.cimis.assignment.repository.TeachingAssignmentRepository;
import rw.cimis.assignment.repository.TeachingAssignmentRepository.AssignmentView;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.curriculum.repository.SyllabusRepository;
import rw.cimis.curriculum.repository.SyllabusRepository.CourseView;
import rw.cimis.school.dto.AssignRequest;
import rw.cimis.school.dto.ClassCoursesDto;
import rw.cimis.school.dto.ClassCoursesDto.CourseRowDto;
import rw.cimis.security.domain.AppUser;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.repository.AppUserRepository;

/**
 * Course allocation: which teacher teaches which course (syllabus) to which class.
 *
 * <p>Courses and their periods per week are the curriculum's (set by administrators); a school
 * only chooses the teacher. Changing the teacher is a handover: the old assignment is archived,
 * its teaching records stay with it and keep counting, and a new assignment starts.
 */
@Service
@RequiredArgsConstructor
public class SchoolAssignmentService {

    private final SchoolContext context;
    private final ClassGroupRepository classRepository;
    private final SyllabusRepository syllabusRepository;
    private final TeachingAssignmentRepository assignmentRepository;
    private final AppUserRepository userRepository;
    private final AuditService auditService;
    private final StaffRosterService rosterService;

    /** Bounded by construction: one school's classes in one year, times their grade's courses. */
    @Transactional(readOnly = true)
    public List<ClassCoursesDto> list(final CurrentUserContext caller, final UUID academicYearId) {
        final UUID schoolId = context.schoolOf(caller);
        final UUID yearId = context.yearOrSelected(academicYearId);
        final var classes = classRepository.findViews(schoolId, yearId).stream()
                .filter(c -> "ACTIVE".equals(c.getState())).toList();
        if (classes.isEmpty()) {
            return List.of();
        }
        final Map<UUID, List<CourseView>> coursesByGrade = publishedCourses(
                classes.stream().map(ClassGroupRepository.ClassView::getGradeId).distinct().toList());
        final Map<String, AssignmentView> assigned = assignmentRepository.findViewsBySchool(schoolId, yearId).stream()
                .collect(Collectors.toMap(a -> a.getClassGroupId() + ":" + a.getSyllabusId(), Function.identity(),
                        (a, b) -> a));
        final Map<UUID, String> teacherNames = userRepository.findAllById(assigned.values().stream()
                .map(AssignmentView::getTeacherUserId).distinct().toList()).stream()
                .collect(Collectors.toMap(AppUser::getId, AppUser::getFullName));

        return classes.stream().map(c -> new ClassCoursesDto(c.getId(), c.getName(), c.getGradeName(),
                c.getCombinationCode(),
                coursesFor(coursesByGrade.getOrDefault(c.getGradeId(), List.of()), c.getCombinationId()).stream()
                        .map(course -> {
                            final AssignmentView a = assigned.get(c.getId() + ":" + course.getSyllabusId());
                            return new CourseRowDto(course.getSyllabusId(), course.getSubjectCode(),
                                    course.getSubjectName(), course.getPeriodsPerWeek(),
                                    a == null ? null : a.getAssignmentId(), a == null ? null : a.getTeacherUserId(),
                                    a == null ? null : teacherNames.get(a.getTeacherUserId()));
                        }).toList())).toList();
    }

    /** Courses of the class's grade still without a teacher, across the current year. */
    @Transactional(readOnly = true)
    public long unassignedCount(final CurrentUserContext caller) {
        return list(caller, null).stream().flatMap(c -> c.courses().stream()).filter(r -> r.teacherId() == null)
                .count();
    }

    @Transactional
    public void assign(final CurrentUserContext caller, final AssignRequest request) {
        final UUID schoolId = context.schoolOf(caller);
        final ClassGroup group = context.requireClass(schoolId, request.classGroupId());
        if (!group.isActive()) {
            throw new BusinessRuleException("That class has been deactivated.");
        }
        final boolean offered = coursesFor(publishedCourses(List.of(group.getGradeId()))
                .getOrDefault(group.getGradeId(), List.of()), group.getCombinationId())
                .stream().anyMatch(c -> c.getSyllabusId().equals(request.syllabusId()));
        if (!offered) {
            throw new BusinessRuleException("That course is not part of the published curriculum for this class's "
                    + "grade and combination.");
        }
        final AppUser teacher = userRepository.findById(request.teacherUserId())
                .filter(u -> schoolId.equals(u.getSchoolId()) && u.isActive() && u.getPosition() != null)
                .orElseThrow(() -> new BusinessRuleException("Choose an active teacher of this school."));
        if (!rosterService.isOnRoster(teacher.getId(), group.getAcademicYearId())) {
            throw new BusinessRuleException(teacher.getFullName() + " is not on this year's staff. Add them under "
                    + "Staff (or copy last year's staff) first.");
        }

        final TeachingAssignment current = assignmentRepository
                .findByClassGroupIdAndSyllabusIdAndState(group.getId(), request.syllabusId(), EEntityState.ACTIVE)
                .orElse(null);
        if (current != null && current.getTeacherUserId().equals(teacher.getId())) {
            return;
        }
        if (current != null) {
            current.setState(EEntityState.INACTIVE);
            assignmentRepository.saveAndFlush(current);
        }
        final TeachingAssignment next = new TeachingAssignment();
        next.setClassGroupId(group.getId());
        next.setSyllabusId(request.syllabusId());
        next.setTeacherUserId(teacher.getId());
        assignmentRepository.saveAndFlush(next);
        auditService.record(caller.userId(), current == null ? "COURSE_ASSIGNED" : "COURSE_HANDED_OVER",
                "teaching_assignment", next.getId(), group.getName() + " to " + teacher.getUsername()
                        + (current == null ? "" : " (was " + current.getId() + ")"));
    }

    @Transactional
    public void unassign(final CurrentUserContext caller, final UUID assignmentId) {
        final UUID schoolId = context.schoolOf(caller);
        final TeachingAssignment assignment = assignmentRepository.findById(assignmentId)
                .filter(TeachingAssignment::isActive)
                .filter(a -> classRepository.findById(a.getClassGroupId())
                        .map(c -> c.getSchoolId().equals(schoolId)).orElse(false))
                .orElseThrow(() -> new ResourceNotFoundException("Course allocation", "id", assignmentId));
        assignment.setState(EEntityState.INACTIVE);
        assignmentRepository.saveAndFlush(assignment);
        auditService.record(caller.userId(), "COURSE_UNASSIGNED", "teaching_assignment", assignmentId, null);
    }

    /** Published syllabi per grade, in the repository's order (see findPublishedCourses). */
    private Map<UUID, List<CourseView>> publishedCourses(final List<UUID> gradeIds) {
        final Map<UUID, List<CourseView>> byGrade = new LinkedHashMap<>();
        for (final CourseView c : syllabusRepository.findPublishedCourses(gradeIds)) {
            byGrade.computeIfAbsent(c.getGradeId(), g -> new ArrayList<>()).add(c);
        }
        return byGrade;
    }

    /**
     * A class's courses: its grade's common syllabi plus those of its combination, one per
     * subject (a combination's own syllabus wins over the common one, then the newest version).
     */
    private static List<CourseView> coursesFor(final List<CourseView> gradeCourses, final UUID combinationId) {
        final Map<UUID, CourseView> bySubject = new LinkedHashMap<>();
        for (final CourseView c : gradeCourses) {
            if (c.getCombinationId() == null || c.getCombinationId().equals(combinationId)) {
                bySubject.putIfAbsent(c.getSubjectId(), c);
            }
        }
        return new ArrayList<>(bySubject.values());
    }
}
