package rw.cimis.assessment.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import rw.cimis.assessment.dto.AssessmentDto;
import rw.cimis.assessment.service.AssessmentService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

@RestController
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;

    /** Bounded by one school and one term, so not paginated. */
    @GetMapping("/api/v1/teacher/assessments")
    public ResponseEntity<List<AssessmentDto>> upcoming(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(assessmentService.upcoming(caller));
    }
}
