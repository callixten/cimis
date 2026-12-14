package rw.cimis.analytics.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.ELevelBand;
import rw.cimis.academic.repository.AcademicYearRepository;
import rw.cimis.academic.service.CalendarService;
import rw.cimis.academic.service.TermCalendar;
import rw.cimis.academic.service.YearScope;
import rw.cimis.analytics.dto.AssignmentDto;
import rw.cimis.analytics.dto.ScheduleItemDto;
import rw.cimis.analytics.dto.TeacherDashboardDto;
import rw.cimis.assignment.repository.TeachingAssignmentRepository;
import rw.cimis.assignment.repository.TeachingAssignmentRepository.AssignmentView;
import rw.cimis.common.exception.AccessDeniedException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.notification.service.NotificationService;
import rw.cimis.prediction.service.CompletionForecaster;
import rw.cimis.progress.domain.EProgressStatus;
import rw.cimis.progress.domain.ETopicStatus;
import rw.cimis.progress.dto.AssignmentProgressDto;
import rw.cimis.progress.dto.SyllabusProgressDto;
import rw.cimis.progress.dto.TopicProgressDto;
import rw.cimis.progress.service.ProgressService;
import rw.cimis.security.model.CurrentUserContext;

/** The teacher-level screens of proposal section 11, assembled from the engines. */
@Service
@RequiredArgsConstructor
public class TeacherWorkspaceService {

    private static final int RECENT_ALERTS = 4;
    private static final int SCHEDULE_ITEMS = 12;

    private final CalendarService calendarService;
    private final YearScope yearScope;
    private final AcademicYearRepository yearRepository;
    private final TeachingAssignmentRepository assignmentRepository;
    private final ProgressService progressService;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public TeacherDashboardDto dashboard(final CurrentUserContext caller) {
        final TermCalendar term = selectedTerm();
        final LocalDate today = calendarService.asOf(term.academicYear());
        final List<AssignmentProgressDto> rows = assignments(caller, term).stream()
                .map(a -> progressService.summary(a, term, today))
                .toList();

        final int planned = rows.stream().mapToInt(AssignmentProgressDto::plannedPeriods).sum();
        final int completed = rows.stream().mapToInt(AssignmentProgressDto::completedPeriods).sum();
        final double total = term.calendar().totalWeeks();
        final double elapsed = Math.min(term.calendar().elapsedWeeks(today), total);

        return new TeacherDashboardDto(term.term().getName(), term.academicYear().getName(),
                term.term().getStartDate(), term.term().getEndDate(),
                (int) Math.max(1, Math.min(Math.ceil(elapsed), Math.ceil(total))), (int) Math.ceil(total),
                Math.round(term.calendar().remainingWeeks(today) * 10) / 10.0,
                total == 0 ? 0 : (int) Math.round(elapsed * 100 / total),
                CompletionForecaster.percent(completed, planned), planned, completed,
                rows.stream().mapToInt(AssignmentProgressDto::pendingPeriods).sum(),
                rows.stream().mapToInt(AssignmentProgressDto::topicsCompleted).sum(),
                rows.stream().mapToInt(AssignmentProgressDto::topicsInProgress).sum(),
                rows.stream().mapToInt(AssignmentProgressDto::topicsTotal).sum(),
                notificationService.unreadCount(caller.userId()),
                worst(rows), rows, notificationService.recent(caller.userId(), RECENT_ALERTS));
    }

    @Transactional(readOnly = true)
    public List<AssignmentDto> myAssignments(final CurrentUserContext caller) {
        return assignments(caller, selectedTerm()).stream()
                .map(a -> new AssignmentDto(a.getAssignmentId(), a.getClassGroupName(), a.getGradeCode(),
                        a.getGradeName(), ELevelBand.valueOf(a.getLevelBand()), a.getSubjectId(),
                        a.getSubjectName(), a.getPeriodsPerWeek()))
                .toList();
    }

    @Transactional(readOnly = true)
    public SyllabusProgressDto syllabus(final CurrentUserContext caller, final UUID assignmentId) {
        final AssignmentView assignment = assignmentRepository.findView(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", "id", assignmentId));
        if (!caller.userId().equals(assignment.getTeacherUserId())) {
            throw new AccessDeniedException("That class is not one of yours.");
        }
        final TermCalendar term = calendarService.calendarFor(termOf(assignment));
        return progressService.syllabus(assignment, term, calendarService.asOf(term.academicYear()));
    }

    /**
     * Upcoming and unfinished topics across every assignment, by the week the plan places them.
     * A topic whose planned start has passed but which is not finished stays on the list with a
     * negative {@code daysUntil} - it is the one the teacher should be on.
     */
    @Transactional(readOnly = true)
    public List<ScheduleItemDto> schedule(final CurrentUserContext caller) {
        final TermCalendar term = selectedTerm();
        final LocalDate today = calendarService.asOf(term.academicYear());
        final List<ScheduleItemDto> items = new ArrayList<>();

        for (final AssignmentView a : assignments(caller, term)) {
            int periodsBefore = 0;
            for (final TopicProgressDto t : progressService.syllabus(a, term, today).topics()) {
                final int week = periodsBefore / a.getPeriodsPerWeek() + 1;
                periodsBefore += t.plannedPeriods();
                if (t.status() == ETopicStatus.COMPLETED) {
                    continue;
                }
                final LocalDate start = term.calendar().startOfTeachingWeek(week);
                items.add(new ScheduleItemDto(a.getAssignmentId(), t.topicId(), t.title(), a.getSubjectName(),
                        a.getGradeName(), a.getClassGroupName(), ELevelBand.valueOf(a.getLevelBand()), week, start,
                        start == null ? null : (Long) ChronoUnit.DAYS.between(today, start), t.status()));
            }
        }
        return items.stream()
                .sorted(Comparator.comparing(ScheduleItemDto::teachingWeek)
                        .thenComparing(ScheduleItemDto::subjectName))
                .limit(SCHEDULE_ITEMS)
                .toList();
    }

    /** The term of the year selected in the header's year switch (the current year by default). */
    private TermCalendar selectedTerm() {
        return calendarService.termFor(yearScope.selected());
    }

    /** An assignment's syllabus is read in the term of its own class's year. */
    private rw.cimis.academic.domain.Term termOf(final AssignmentView assignment) {
        return calendarService.termFor(yearRepository.findById(assignment.getAcademicYearId()).orElseThrow()).term();
    }

    private List<AssignmentView> assignments(final CurrentUserContext caller, final TermCalendar term) {
        return assignmentRepository.findViewsByTeacher(caller.userId(), term.academicYear().getId());
    }

    private static EProgressStatus worst(final List<AssignmentProgressDto> rows) {
        return rows.stream().map(r -> r.forecast().status())
                .max(Comparator.comparingInt(Enum::ordinal))
                .orElse(EProgressStatus.ON_TRACK);
    }
}
