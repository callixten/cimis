package rw.cimis.school.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import rw.cimis.school.dto.SchoolCombinationsDto;
import rw.cimis.school.dto.SchoolCombinationsRequest;
import rw.cimis.school.service.SchoolCombinationService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/**
 * The combinations and pathways the caller's school offers. HEAD_TEACHER (route table:
 * /api/v1/school/**). The catalogue itself is the administrators' (/admin/academic/pathways).
 */
@RestController
@RequestMapping("/api/v1/school/combinations")
@RequiredArgsConstructor
public class SchoolCombinationController {

    private final SchoolCombinationService service;

    /** Bounded by construction: the national catalogue. */
    @GetMapping
    public ResponseEntity<SchoolCombinationsDto> get(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(service.get(caller));
    }

    @PutMapping
    public ResponseEntity<SchoolCombinationsDto> save(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final SchoolCombinationsRequest request) {
        return ResponseEntity.ok(service.save(caller, request.combinationIds()));
    }
}
