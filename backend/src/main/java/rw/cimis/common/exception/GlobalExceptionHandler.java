package rw.cimis.common.exception;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import rw.cimis.common.dto.ErrorResponseDto;

/** Single place every exception becomes an HTTP status and an {@link ErrorResponseDto}. */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(final ResourceNotFoundException ex,
            final HttpServletRequest request) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponseDto> handleBusinessRule(final BusinessRuleException ex,
            final HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponseDto> handleConflict(final ConflictException ex,
            final HttpServletRequest request) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDto> handleAuthentication(final AuthenticationException ex,
            final HttpServletRequest request) {
        // INFO, not WARN: failed logins are routine, and a noisy log gets ignored.
        log.info("[Security] - AUTH_FAILED: path: {}, reason: {}", request.getRequestURI(), ex.getMessage());
        return buildError(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccessDenied(final AccessDeniedException ex,
            final HttpServletRequest request) {
        log.warn("[Security] - ACCESS_DENIED: path: {}, reason: {}", request.getRequestURI(), ex.getMessage());
        return buildError(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(final MethodArgumentNotValidException ex,
            final HttpServletRequest request) {
        final Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ex.getBindingResult().getGlobalErrors()
                .forEach(error -> fieldErrors.putIfAbsent(error.getObjectName(), error.getDefaultMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ErrorResponseDto.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message("Validation failed")
                .path(request.getRequestURI())
                .validationErrors(fieldErrors)
                .build());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponseDto> handleConstraintViolation(final ConstraintViolationException ex,
            final HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponseDto> handleStaleUpdate(final OptimisticLockingFailureException ex,
            final HttpServletRequest request) {
        log.warn("[Data] - STALE_UPDATE: path: {}", request.getRequestURI());
        return buildError(HttpStatus.CONFLICT,
                "This record was changed by someone else while you were working on it. Reload and try again.",
                request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDto> handleDataIntegrity(final DataIntegrityViolationException ex,
            final HttpServletRequest request) {
        final String rootCause = rootCauseMessage(ex);
        log.warn("[Data] - CONSTRAINT_VIOLATION: path: {}, cause: {}", request.getRequestURI(), rootCause);
        return buildError(HttpStatus.CONFLICT, mapConstraintMessage(rootCause), request);
    }

    @ExceptionHandler({ MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class })
    public ResponseEntity<ErrorResponseDto> handleBadRequest(final Exception ex,
            final HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, "Malformed request: " + ex.getMessage(), request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDto> handleMethodNotAllowed(final HttpRequestMethodNotSupportedException ex,
            final HttpServletRequest request) {
        return buildError(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage(), request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNoResource(final NoResourceFoundException ex,
            final HttpServletRequest request) {
        return buildError(HttpStatus.NOT_FOUND, "No endpoint " + request.getRequestURI(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleUnexpected(final Exception ex,
            final HttpServletRequest request) {
        log.error("[System] - UNEXPECTED_ERROR: path: {}", request.getRequestURI(), ex);
        // Never leak a stack trace, SQL fragment or constraint name to the client.
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.", request);
    }

    /** Turns a named constraint into a sentence the user can act on. */
    private String mapConstraintMessage(final String rootCause) {
        if (rootCause == null) {
            return "The data conflicts with an existing record.";
        }
        final String cause = rootCause.toLowerCase();
        if (cause.contains("uq_app_user_username")) {
            return "That username is already taken.";
        }
        if (cause.contains("uq_class_group")) {
            return "Your school already has a class with that name in this academic year.";
        }
        if (cause.contains("uq_student_code")) {
            return "Another student of your school already has that student code.";
        }
        if (cause.contains("uq_enrollment_student_year")) {
            return "That student is already in a class this academic year.";
        }
        if (cause.contains("ck_school_logo")) {
            return "Upload the logo as a PNG or JPEG image of at most 512 KB.";
        }
        if (cause.contains("ck_app_user_position")) {
            return "That position does not match the account's role.";
        }
        if (cause.contains("uq_assignment_class_syllabus")) {
            return "That class already has a teacher assigned for this subject.";
        }
        if (cause.contains("ck_teaching_record_periods")) {
            return "A lesson record must cover between 1 and 10 periods.";
        }
        if (cause.contains("uq_district_code") || cause.contains("uq_sector_code")
                || cause.contains("uq_school_code") || cause.contains("uq_grade_code")
                || cause.contains("uq_subject_code") || cause.contains("uq_curriculum_version_code")) {
            return "That code is already used. Choose another code.";
        }
        if (cause.contains("uq_district_name")) {
            return "A district with that name already exists.";
        }
        if (cause.contains("uq_sector_name")) {
            return "That district already has a sector with this name.";
        }
        if (cause.contains("uq_academic_year_name")) {
            return "An academic year with that name already exists.";
        }
        if (cause.contains("uq_academic_year_current")) {
            return "Another academic year was opened at the same time. Reload the page and try again.";
        }
        if (cause.contains("uq_school_staff_year")) {
            return "That staff member is already on this year's staff.";
        }
        if (cause.contains("uq_term")) {
            return "That academic year already has a term with this number.";
        }
        if (cause.contains("uq_syllabus_combination")) {
            return "This curriculum version already has a syllabus for that grade, subject and combination.";
        }
        if (cause.contains("uq_pathway_code") || cause.contains("uq_combination_code")) {
            return "That code is already used. Choose another code.";
        }
        if (cause.contains("uq_school_combination")) {
            return "Your school already offers that combination.";
        }
        if (cause.contains("ck_grade_level_band") || cause.contains("ck_pathway_level")) {
            return "Choose one of the listed levels.";
        }
        if (cause.contains("uq_syllabus")) {
            return "This curriculum version already has a syllabus for that grade and subject.";
        }
        if (cause.contains("uq_curriculum_unit")) {
            return "This syllabus already has a unit with that number.";
        }
        if (cause.contains("uq_topic")) {
            return "This unit already has a topic with that number.";
        }
        if (cause.contains("uq_learning_outcome")) {
            return "This topic already has an outcome with that number.";
        }
        if (cause.contains("ck_term_no") || cause.contains("ck_topic_planned_term")) {
            return "The term number must be 1, 2 or 3.";
        }
        if (cause.contains("_dates")) {
            return "The end date must come after the start date.";
        }
        if (cause.contains("ck_app_user_scope")) {
            return "The role and its district, sector or school do not match.";
        }
        if (cause.contains("violates foreign key constraint")) {
            return "A referenced record does not exist, or is still referenced elsewhere.";
        }
        return "The data conflicts with an existing record or violates a rule.";
    }

    private String rootCauseMessage(final Throwable ex) {
        Throwable current = ex;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current.getMessage();
    }

    private ResponseEntity<ErrorResponseDto> buildError(final HttpStatus status, final String message,
            final HttpServletRequest request) {
        return ResponseEntity.status(status).body(ErrorResponseDto.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(request.getRequestURI())
                .build());
    }
}
