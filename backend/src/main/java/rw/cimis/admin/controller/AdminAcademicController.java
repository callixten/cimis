package rw.cimis.admin.controller;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import rw.cimis.admin.dto.AcademicYearDto;
import rw.cimis.admin.dto.AcademicYearRequest;
import rw.cimis.admin.dto.CalendarBreakDto;
import rw.cimis.admin.dto.CalendarBreakRequest;
import rw.cimis.admin.dto.GradeDto;
import rw.cimis.admin.dto.GradeRequest;
import rw.cimis.admin.dto.SubjectDto;
import rw.cimis.admin.dto.SubjectRequest;
import rw.cimis.admin.dto.TermDto;
import rw.cimis.admin.dto.TermRequest;
import rw.cimis.admin.service.AdminAcademicService;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/**
 * Academic calendar and the grade/subject catalogues. Lists are bounded by construction (see the
 * service). SYSTEM_ADMIN only (route table: /api/v1/admin/**).
 */
@RestController
@RequestMapping("/api/v1/admin/academic")
@RequiredArgsConstructor
public class AdminAcademicController {

    private final AdminAcademicService service;

    @GetMapping("/years")
    public ResponseEntity<List<AcademicYearDto>> years() {
        return ResponseEntity.ok(service.years());
    }

    @PostMapping("/years")
    public ResponseEntity<AcademicYearDto> createYear(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final AcademicYearRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveYear(caller, null, request));
    }

    @PutMapping("/years/{id}")
    public ResponseEntity<AcademicYearDto> updateYear(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final AcademicYearRequest request) {
        return ResponseEntity.ok(service.saveYear(caller, id, request));
    }

    /** Makes the year the current one; the previous current year is closed. */
    @PostMapping("/years/{id}/open")
    public ResponseEntity<AcademicYearDto> openYear(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(service.openYear(caller, id));
    }

    @GetMapping("/years/{yearId}/terms")
    public ResponseEntity<List<TermDto>> terms(@PathVariable final UUID yearId) {
        return ResponseEntity.ok(service.terms(yearId));
    }

    @PostMapping("/terms")
    public ResponseEntity<TermDto> createTerm(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final TermRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveTerm(caller, null, request));
    }

    @PutMapping("/terms/{id}")
    public ResponseEntity<TermDto> updateTerm(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final TermRequest request) {
        return ResponseEntity.ok(service.saveTerm(caller, id, request));
    }

    @GetMapping("/terms/{termId}/breaks")
    public ResponseEntity<List<CalendarBreakDto>> breaks(@PathVariable final UUID termId) {
        return ResponseEntity.ok(service.breaks(termId));
    }

    @PostMapping("/breaks")
    public ResponseEntity<CalendarBreakDto> createBreak(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final CalendarBreakRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveBreak(caller, null, request));
    }

    @PutMapping("/breaks/{id}")
    public ResponseEntity<CalendarBreakDto> updateBreak(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final CalendarBreakRequest request) {
        return ResponseEntity.ok(service.saveBreak(caller, id, request));
    }

    @GetMapping("/grades")
    public ResponseEntity<List<GradeDto>> grades() {
        return ResponseEntity.ok(service.grades());
    }

    @PostMapping("/grades")
    public ResponseEntity<GradeDto> createGrade(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final GradeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveGrade(caller, null, request));
    }

    @PutMapping("/grades/{id}")
    public ResponseEntity<GradeDto> updateGrade(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final GradeRequest request) {
        return ResponseEntity.ok(service.saveGrade(caller, id, request));
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<SubjectDto>> subjects() {
        return ResponseEntity.ok(service.subjects());
    }

    @PostMapping("/subjects")
    public ResponseEntity<SubjectDto> createSubject(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final SubjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveSubject(caller, null, request));
    }

    @PutMapping("/subjects/{id}")
    public ResponseEntity<SubjectDto> updateSubject(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final SubjectRequest request) {
        return ResponseEntity.ok(service.saveSubject(caller, id, request));
    }

    /** {@code kind}: years, terms, breaks, grades or subjects. */
    @PostMapping("/{kind}/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final String kind, @PathVariable final UUID id) {
        service.setActive(caller, kind(kind), id, false);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{kind}/{id}/activate")
    public ResponseEntity<Void> activate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final String kind, @PathVariable final UUID id) {
        service.setActive(caller, kind(kind), id, true);
        return ResponseEntity.noContent().build();
    }

    private static AdminAcademicService.Kind kind(final String value) {
        try {
            return AdminAcademicService.Kind.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (final IllegalArgumentException ex) {
            throw new ResourceNotFoundException("No academic list called '" + value + "'.");
        }
    }
}
