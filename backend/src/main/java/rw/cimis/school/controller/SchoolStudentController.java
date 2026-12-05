package rw.cimis.school.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.school.dto.StudentDto;
import rw.cimis.school.dto.StudentRequest;
import rw.cimis.school.service.SchoolStudentService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/** The caller's school roster. HEAD_TEACHER (route table: /api/v1/school/**). */
@RestController
@RequestMapping("/api/v1/school/students")
@RequiredArgsConstructor
public class SchoolStudentController {

    private final SchoolStudentService service;

    @GetMapping
    public ResponseEntity<PageResponseDto<StudentDto>> search(@CurrentUser final CurrentUserContext caller,
            @RequestParam(required = false) final UUID academicYearId,
            @RequestParam(required = false) final String q,
            @RequestParam(required = false) final UUID classGroupId,
            @RequestParam(required = false) final EEntityState state,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "20") final int size) {
        return ResponseEntity.ok(service.search(caller, academicYearId, q, classGroupId, state, page, size));
    }

    @PostMapping
    public ResponseEntity<StudentDto> create(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(caller, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDto> update(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final StudentRequest request) {
        return ResponseEntity.ok(service.update(caller, id, request));
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<StudentDto> deactivate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(service.setActive(caller, id, false));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<StudentDto> activate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(service.setActive(caller, id, true));
    }
}
