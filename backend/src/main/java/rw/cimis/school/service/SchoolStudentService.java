package rw.cimis.school.service;

import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.domain.ClassGroup;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.common.util.PageRequestUtils;
import rw.cimis.school.domain.Student;
import rw.cimis.school.domain.StudentEnrollment;
import rw.cimis.school.dto.StudentDto;
import rw.cimis.school.dto.StudentRequest;
import rw.cimis.school.repository.StudentEnrollmentRepository;
import rw.cimis.school.repository.StudentRepository;
import rw.cimis.security.model.CurrentUserContext;

/**
 * The caller's school roster. A student is in at most one class per academic year; a move
 * archives the old enrolment, so the history of who sat in which class stays.
 */
@Service
@RequiredArgsConstructor
public class SchoolStudentService {

    private final SchoolContext context;
    private final StudentRepository studentRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public PageResponseDto<StudentDto> search(final CurrentUserContext caller, final UUID academicYearId,
            final String q, final UUID classGroupId, final EEntityState state, final int page, final int size) {
        final String pattern = q == null || q.isBlank() ? "" : "%" + q.trim().toLowerCase() + "%";
        return PageResponseDto.from(studentRepository.search(context.schoolOf(caller),
                context.yearOrSelected(academicYearId), pattern, classGroupId == null ? "" : classGroupId.toString(),
                state == null ? "" : state.name(), PageRequestUtils.unsortedClamped(page, size)),
                v -> new StudentDto(v.getId(), v.getStudentCode(), v.getFullName(), v.getSex(), v.getDateOfBirth(),
                        v.getGuardianPhone(), v.getClassGroupId(), v.getClassGroupName(), "ACTIVE".equals(v.getState())));
    }

    @Transactional
    public StudentDto create(final CurrentUserContext caller, final StudentRequest request) {
        final Student student = new Student();
        student.setSchoolId(context.schoolOf(caller));
        apply(student, request);
        studentRepository.saveAndFlush(student);
        place(student, request);
        auditService.record(caller.userId(), "STUDENT_REGISTERED", "student", student.getId(),
                student.getStudentCode());
        return view(student, context.yearOrSelected(request.academicYearId()));
    }

    @Transactional
    public StudentDto update(final CurrentUserContext caller, final UUID id, final StudentRequest request) {
        final Student student = load(caller, id);
        apply(student, request);
        studentRepository.saveAndFlush(student);
        place(student, request);
        auditService.record(caller.userId(), "STUDENT_UPDATED", "student", id, null);
        return view(student, context.yearOrSelected(request.academicYearId()));
    }

    @Transactional
    public StudentDto setActive(final CurrentUserContext caller, final UUID id, final boolean active) {
        final Student student = load(caller, id);
        student.setState(active ? EEntityState.ACTIVE : EEntityState.INACTIVE);
        studentRepository.saveAndFlush(student);
        auditService.record(caller.userId(), active ? "STUDENT_ACTIVATED" : "STUDENT_DEACTIVATED", "student", id,
                null);
        return view(student, context.selectedYear().getId());
    }

    private void apply(final Student student, final StudentRequest request) {
        student.setStudentCode(request.studentCode().trim().toUpperCase());
        student.setFullName(request.fullName().trim());
        student.setSex(request.sex());
        student.setDateOfBirth(request.dateOfBirth());
        student.setGuardianPhone(request.guardianPhone() == null || request.guardianPhone().isBlank() ? null
                : request.guardianPhone().trim());
    }

    /** Puts the student in the requested class for the year, or takes them out of any class. */
    private void place(final Student student, final StudentRequest request) {
        final UUID yearId = context.yearOrSelected(request.academicYearId());
        if (request.classGroupId() != null) {
            final ClassGroup group = context.requireClass(student.getSchoolId(), request.classGroupId());
            if (!group.getAcademicYearId().equals(yearId)) {
                throw new BusinessRuleException("That class belongs to another academic year.");
            }
            if (!group.isActive()) {
                throw new BusinessRuleException("That class has been deactivated. Choose another class.");
            }
        }
        final StudentEnrollment current = enrollmentRepository
                .findByStudentIdAndAcademicYearIdAndState(student.getId(), yearId, EEntityState.ACTIVE).orElse(null);
        if (current != null && Objects.equals(current.getClassGroupId(), request.classGroupId())) {
            return;
        }
        if (current != null) {
            current.setState(EEntityState.INACTIVE);
            enrollmentRepository.saveAndFlush(current);
        }
        if (request.classGroupId() != null) {
            final StudentEnrollment next = new StudentEnrollment();
            next.setStudentId(student.getId());
            next.setClassGroupId(request.classGroupId());
            next.setAcademicYearId(yearId);
            enrollmentRepository.saveAndFlush(next);
        }
    }

    private Student load(final CurrentUserContext caller, final UUID id) {
        final UUID schoolId = context.schoolOf(caller);
        return studentRepository.findById(id).filter(s -> s.getSchoolId().equals(schoolId))
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
    }

    private StudentDto view(final Student s, final UUID yearId) {
        final StudentEnrollment en = enrollmentRepository
                .findByStudentIdAndAcademicYearIdAndState(s.getId(), yearId, EEntityState.ACTIVE).orElse(null);
        return new StudentDto(s.getId(), s.getStudentCode(), s.getFullName(), s.getSex(), s.getDateOfBirth(),
                s.getGuardianPhone(), en == null ? null : en.getClassGroupId(),
                en == null ? null : context.requireClass(s.getSchoolId(), en.getClassGroupId()).getName(), s.isActive());
    }
}
