package rw.cimis.school.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import rw.cimis.school.dto.AssignRequest;
import rw.cimis.school.dto.ClassCoursesDto;
import rw.cimis.school.dto.SchoolLookupsDto;
import rw.cimis.school.dto.SchoolSummaryDto;
import rw.cimis.school.service.SchoolAssignmentService;
import rw.cimis.school.service.SchoolLookupService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/** Course allocation, pickers and dashboard counts. HEAD_TEACHER (route table: /api/v1/school/**). */
@RestController
@RequestMapping("/api/v1/school")
@RequiredArgsConstructor
public class SchoolCourseController {

    private final SchoolAssignmentService assignmentService;
    private final SchoolLookupService lookupService;

    /** Bounded by construction: one school's classes in one year, times their grade's courses. */
    @GetMapping("/assignments")
    public ResponseEntity<List<ClassCoursesDto>> assignments(@CurrentUser final CurrentUserContext caller,
            @RequestParam(required = false) final UUID academicYearId) {
        return ResponseEntity.ok(assignmentService.list(caller, academicYearId));
    }

    @PutMapping("/assignments")
    public ResponseEntity<Void> assign(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final AssignRequest request) {
        assignmentService.assign(caller, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/assignments/{id}")
    public ResponseEntity<Void> unassign(@CurrentUser final CurrentUserContext caller, @PathVariable final UUID id) {
        assignmentService.unassign(caller, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/lookups")
    public ResponseEntity<SchoolLookupsDto> lookups(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(lookupService.lookups(caller));
    }

    @GetMapping("/summary")
    public ResponseEntity<SchoolSummaryDto> summary(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(lookupService.summary(caller));
    }
}
