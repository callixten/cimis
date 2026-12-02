package rw.cimis.progress.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.ELevelBand;
import rw.cimis.academic.service.TermCalendar;
import rw.cimis.assignment.repository.TeachingAssignmentRepository.AssignmentView;
import rw.cimis.curriculum.repository.TopicRepository;
import rw.cimis.curriculum.repository.TopicRepository.TopicView;
import rw.cimis.prediction.dto.ForecastDto;
import rw.cimis.prediction.service.CompletionForecaster;
import rw.cimis.prediction.service.PredictionService;
import rw.cimis.progress.domain.ETopicStatus;
import rw.cimis.progress.dto.AssignmentProgressDto;
import rw.cimis.progress.dto.SyllabusProgressDto;
import rw.cimis.progress.dto.TopicProgressDto;
import rw.cimis.teaching.repository.TeachingRecordRepository;
import rw.cimis.teaching.repository.TeachingRecordRepository.TopicPeriods;

/**
 * The Progress Engine (proposal section 9.1).
 *
 * <p>Three rules hold every figure it produces:
 * <ul>
 *   <li><b>Only VALIDATED records count.</b> Submitted ones are reported separately as pending.
 *   <li><b>A topic counts at most its plan.</b> Over-teaching one topic does not complete another.
 *   <li><b>Nothing is stored.</b> Every call sums the records again, so a validation or rejection
 *       is visible on the next read everywhere.
 * </ul>
 *
 * <p>Scope is one term: the topics planned for the current term's number.
 */
@Service
@RequiredArgsConstructor
public class ProgressService {

    private final TopicRepository topicRepository;
    private final TeachingRecordRepository teachingRecordRepository;
    private final PredictionService predictionService;

    @Transactional(readOnly = true)
    public SyllabusProgressDto syllabus(final AssignmentView assignment, final TermCalendar term, final LocalDate today) {
        final Computed computed = compute(assignment, term, today);
        return new SyllabusProgressDto(term.term().getName(), computed.summary(), computed.topics());
    }

    @Transactional(readOnly = true)
    public AssignmentProgressDto summary(final AssignmentView assignment, final TermCalendar term, final LocalDate today) {
        return compute(assignment, term, today).summary();
    }

    private record Computed(AssignmentProgressDto summary, List<TopicProgressDto> topics) {
    }

    private Computed compute(final AssignmentView assignment, final TermCalendar term, final LocalDate today) {
        final int perWeek = assignment.getPeriodsPerWeek();
        final List<TopicView> topicViews = topicRepository.findTermTopics(
                assignment.getSyllabusId(), term.term().getTermNo());
        final Map<UUID, TopicPeriods> sums = teachingRecordRepository
                .sumPeriodsByTopic(assignment.getAssignmentId()).stream()
                .collect(Collectors.toMap(TopicPeriods::getTopicId, Function.identity()));

        final List<TopicProgressDto> topics = new ArrayList<>();
        int planned = 0;
        int completed = 0;
        int pending = 0;
        int done = 0;
        int inProgress = 0;
        for (final TopicView t : topicViews) {
            final TopicPeriods s = sums.get(t.getTopicId());
            final int topicPlanned = t.getPlannedPeriods();
            final int topicCompleted = s == null ? 0 : (int) Math.min(s.getValidatedPeriods(), topicPlanned);
            final int topicPending = s == null ? 0 : s.getPendingPeriods().intValue();
            final ETopicStatus status = ETopicStatus.of(topicCompleted, topicPlanned);

            topics.add(new TopicProgressDto(t.getTopicId(), t.getUnitNo(), t.getUnitTitle(), t.getTopicNo(),
                    t.getTitle(), topicPlanned, topicCompleted, topicPending, weeks(topicPlanned, perWeek),
                    weeks(topicCompleted, perWeek), CompletionForecaster.percent(topicCompleted, topicPlanned),
                    status));
            planned += topicPlanned;
            completed += topicCompleted;
            pending += topicPending;
            done += status == ETopicStatus.COMPLETED ? 1 : 0;
            inProgress += status == ETopicStatus.IN_PROGRESS ? 1 : 0;
        }

        final LocalDate windowStart = predictionService.paceWindowStart(term.calendar(), today);
        final int recent = (int) teachingRecordRepository.sumValidatedPeriodsBetween(
                assignment.getAssignmentId(), windowStart, today);
        final ForecastDto forecast = predictionService.forecast(term.calendar(), today, planned, completed, recent);

        final AssignmentProgressDto summary = new AssignmentProgressDto(assignment.getAssignmentId(),
                assignment.getClassGroupName(), assignment.getGradeCode(), assignment.getGradeName(),
                ELevelBand.valueOf(assignment.getLevelBand()), assignment.getSubjectId(),
                assignment.getSubjectName(), perWeek, planned, completed, pending,
                CompletionForecaster.percent(completed, planned), done, inProgress, topicViews.size(),
                weeks(planned, perWeek), weeks(completed, perWeek), forecast);
        return new Computed(summary, topics);
    }

    private static double weeks(final int periods, final int periodsPerWeek) {
        return Math.round(periods * 10.0 / periodsPerWeek) / 10.0;
    }
}
