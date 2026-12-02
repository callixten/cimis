package rw.cimis.assessment.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.service.CalendarService;
import rw.cimis.assessment.domain.EAssessmentKind;
import rw.cimis.assessment.dto.AssessmentDto;
import rw.cimis.assessment.repository.AssessmentPlanRepository;
import rw.cimis.security.model.CurrentUserContext;

/** Assessment Planner: read-only in this skeleton; planning assessments comes next. */
@Service
@RequiredArgsConstructor
public class AssessmentService {

    private final AssessmentPlanRepository assessmentPlanRepository;
    private final CalendarService calendarService;

    @Transactional(readOnly = true)
    public List<AssessmentDto> upcoming(final CurrentUserContext caller) {
        final LocalDate today = calendarService.today();
        return assessmentPlanRepository.findUpcomingForTeacher(caller.requireSchoolId(),
                calendarService.currentTerm().term().getId(), caller.userId(), today).stream()
                .map(v -> {
                    final EAssessmentKind kind = EAssessmentKind.valueOf(v.getKind());
                    return new AssessmentDto(v.getId(), kind, kind.getLabel(), v.getTitle(), v.getScheduledOn(),
                            ChronoUnit.DAYS.between(today, v.getScheduledOn()), v.getPreparationPct(),
                            v.getClassGroupName(), v.getSubjectName());
                })
                .toList();
    }
}
