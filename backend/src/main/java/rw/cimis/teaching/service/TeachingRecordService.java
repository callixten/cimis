package rw.cimis.teaching.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.AcademicYear;
import rw.cimis.academic.repository.AcademicYearRepository;
import rw.cimis.academic.service.CalendarService;
import rw.cimis.assignment.domain.TeachingAssignment;
import rw.cimis.assignment.repository.TeachingAssignmentRepository;
import rw.cimis.assignment.repository.TeachingAssignmentRepository.AssignmentView;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.common.exception.AccessDeniedException;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.common.util.PageRequestUtils;
import rw.cimis.curriculum.repository.TopicRepository;
import rw.cimis.notification.domain.ESeverity;
import rw.cimis.notification.service.NotificationService;
import rw.cimis.organization.service.OrgScopeService;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.teaching.domain.ETeachingRecordStatus;
import rw.cimis.teaching.domain.TeachingRecord;
import rw.cimis.teaching.dto.CreateTeachingRecordRequest;
import rw.cimis.teaching.dto.TeachingRecordDto;
import rw.cimis.teaching.mapper.TeachingRecordMapper;
import rw.cimis.teaching.repository.TeachingRecordRepository;

/**
 * Workflow steps 4 and 5: a teacher records a lesson, the Head Teacher / DOS validates or
 * rejects it. Only validated records reach the Progress Engine.
 *
 * <p>Records are evidence, so they are never edited or deleted. A wrong one is rejected with a
 * reason and the teacher records the lesson again.
 */
@Service
@RequiredArgsConstructor
public class TeachingRecordService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

    private final TeachingRecordRepository teachingRecordRepository;
    private final TeachingAssignmentRepository assignmentRepository;
    private final TopicRepository topicRepository;
    private final AcademicYearRepository academicYearRepository;
    private final CalendarService calendarService;
    private final OrgScopeService orgScopeService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    @Transactional
    public TeachingRecordDto record(final CurrentUserContext caller, final CreateTeachingRecordRequest request) {
        final AssignmentView assignment = assignmentRepository.findView(request.assignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", "id", request.assignmentId()));
        final TeachingAssignment row = assignmentRepository.findById(request.assignmentId()).orElseThrow();
        if (!caller.userId().equals(assignment.getTeacherUserId()) || !row.isActive()) {
            throw new AccessDeniedException("You can only record lessons for your own classes.");
        }
        if (!topicRepository.belongsToSyllabus(request.topicId(), assignment.getSyllabusId())) {
            throw new BusinessRuleException("That topic is not part of this class's " + assignment.getSubjectName()
                    + " syllabus.");
        }

        final LocalDate today = calendarService.today();
        if (request.taughtOn().isAfter(today)) {
            throw new BusinessRuleException("A lesson cannot be recorded before it is taught.");
        }
        final AcademicYear year = academicYearRepository.findById(assignment.getAcademicYearId()).orElseThrow();
        if (request.taughtOn().isBefore(year.getStartDate()) || request.taughtOn().isAfter(year.getEndDate())) {
            throw new BusinessRuleException("The date is outside the " + year.getName() + " academic year.");
        }

        final TeachingRecord record = new TeachingRecord();
        record.setAssignmentId(request.assignmentId());
        record.setTopicId(request.topicId());
        record.setTaughtOn(request.taughtOn());
        record.setPeriods(request.periods().shortValue());
        record.setContentCovered(request.contentCovered().trim());
        record.setRemarks(request.remarks() == null || request.remarks().isBlank() ? null : request.remarks().trim());
        record.setStatus(ETeachingRecordStatus.SUBMITTED);
        record.setSubmittedByUserId(caller.userId());
        teachingRecordRepository.saveAndFlush(record);

        auditService.record(caller.userId(), "TEACHING_RECORD_SUBMITTED", "teaching_record", record.getId(),
                request.periods() + " period(s) on " + request.taughtOn());
        return TeachingRecordMapper.toDto(teachingRecordRepository.findView(record.getId()));
    }

    @Transactional(readOnly = true)
    public PageResponseDto<TeachingRecordDto> mine(final CurrentUserContext caller, final int page, final int size) {
        return PageResponseDto.from(teachingRecordRepository.findBySubmitter(caller.userId(),
                PageRequestUtils.unsortedClamped(page, size)), TeachingRecordMapper::toDto);
    }

    /** The caller's school's validation queue. The school comes from the token. */
    @Transactional(readOnly = true)
    public PageResponseDto<TeachingRecordDto> pending(final CurrentUserContext caller, final int page, final int size) {
        return PageResponseDto.from(teachingRecordRepository.findPendingBySchool(caller.requireSchoolId(),
                PageRequestUtils.unsortedClamped(page, size)), TeachingRecordMapper::toDto);
    }

    @Transactional
    public TeachingRecordDto validate(final CurrentUserContext caller, final UUID recordId) {
        final TeachingRecord record = loadForReview(caller, recordId);
        record.setStatus(ETeachingRecordStatus.VALIDATED);
        stampReview(caller, record);
        auditService.record(caller.userId(), "TEACHING_RECORD_VALIDATED", "teaching_record", recordId, null);
        return TeachingRecordMapper.toDto(teachingRecordRepository.findView(recordId));
    }

    @Transactional
    public TeachingRecordDto reject(final CurrentUserContext caller, final UUID recordId, final String reason) {
        final TeachingRecord record = loadForReview(caller, recordId);
        record.setStatus(ETeachingRecordStatus.REJECTED);
        record.setRejectionReason(reason.trim());
        stampReview(caller, record);
        auditService.record(caller.userId(), "TEACHING_RECORD_REJECTED", "teaching_record", recordId, reason.trim());

        final TeachingRecordDto dto = TeachingRecordMapper.toDto(teachingRecordRepository.findView(recordId));
        notificationService.notify(record.getSubmittedByUserId(), ESeverity.WARNING, "Lesson record returned",
                dto.subjectName() + " " + dto.classGroupName() + ", " + DAY.format(dto.taughtOn()) + " (" + dto.topicTitle()
                        + "): " + reason.trim(),
                "/record");
        return dto;
    }

    /**
     * The record must be pending, in the reviewer's own school, and not their own teaching. The
     * last two are also database CHECKs/scope rules; checking here gives a readable message.
     */
    private TeachingRecord loadForReview(final CurrentUserContext caller, final UUID recordId) {
        final TeachingRecord record = teachingRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Teaching record", "id", recordId));
        final AssignmentView assignment = assignmentRepository.findView(record.getAssignmentId()).orElseThrow();
        orgScopeService.requireSchoolAccess(caller, assignment.getSchoolId());
        if (record.getStatus() != ETeachingRecordStatus.SUBMITTED) {
            throw new BusinessRuleException("This record has already been " + record.getStatus().getLabel().toLowerCase()
                    + ".");
        }
        if (caller.userId().equals(record.getSubmittedByUserId())) {
            throw new BusinessRuleException("You cannot review your own teaching record.");
        }
        return record;
    }

    private void stampReview(final CurrentUserContext caller, final TeachingRecord record) {
        record.setReviewedAt(OffsetDateTime.now(ZoneOffset.UTC));
        record.setReviewedByUserId(caller.userId());
        teachingRecordRepository.saveAndFlush(record);
    }
}
