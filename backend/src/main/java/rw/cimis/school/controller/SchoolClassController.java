package rw.cimis.school.controller;

import java.util.List;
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
import rw.cimis.school.dto.ClassDto;
import rw.cimis.school.dto.ClassRequest;
import rw.cimis.school.dto.CopyResultDto;
import rw.cimis.school.service.SchoolClassService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/** Classes of the caller's school. HEAD_TEACHER (route table: /api/v1/school/**). */
@RestController
@RequestMapping("/api/v1/school/classes")
@RequiredArgsConstructor
public class SchoolClassController {

    private final SchoolClassService service;

    /** Bounded by construction: one school's classes in one year. */
    @GetMapping
    public ResponseEntity<List<ClassDto>> list(@CurrentUser final CurrentUserContext caller,
            @RequestParam(required = false) final UUID academicYearId) {
        return ResponseEntity.ok(service.list(caller, academicYearId));
    }

    @PostMapping
    public ResponseEntity<ClassDto> create(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final ClassRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(caller, request));
    }

    /** Brings last year's classes into the year selected in the header's year switch. */
    @PostMapping("/copy-from-last-year")
    public ResponseEntity<CopyResultDto> copyFromLastYear(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(service.copyFromLastYear(caller));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClassDto> update(@CurrentUser final CurrentUserContext caller, @PathVariable final UUID id,
            @RequestBody @Valid final ClassRequest request) {
        return ResponseEntity.ok(service.update(caller, id, request));
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<ClassDto> deactivate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(service.setActive(caller, id, false));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<ClassDto> activate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(service.setActive(caller, id, true));
    }
}
