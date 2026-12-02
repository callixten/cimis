package rw.cimis.analytics.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import rw.cimis.analytics.dto.AssignmentDto;
import rw.cimis.analytics.dto.ScheduleItemDto;
import rw.cimis.analytics.dto.TeacherDashboardDto;
import rw.cimis.analytics.service.TeacherWorkspaceService;
import rw.cimis.progress.dto.SyllabusProgressDto;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/** Teacher screens. The teacher is always the caller; no endpoint takes a teacher id. */
@RestController
@RequestMapping("/api/v1/teacher")
@RequiredArgsConstructor
public class TeacherWorkspaceController {

    private final TeacherWorkspaceService teacherWorkspaceService;

    @GetMapping("/dashboard")
    public ResponseEntity<TeacherDashboardDto> dashboard(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(teacherWorkspaceService.dashboard(caller));
    }

    /** Bounded by construction (a teacher's classes in one year), so not paginated. */
    @GetMapping("/assignments")
    public ResponseEntity<List<AssignmentDto>> assignments(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(teacherWorkspaceService.myAssignments(caller));
    }

    @GetMapping("/assignments/{assignmentId}/syllabus")
    public ResponseEntity<SyllabusProgressDto> syllabus(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID assignmentId) {
        return ResponseEntity.ok(teacherWorkspaceService.syllabus(caller, assignmentId));
    }

    @GetMapping("/schedule")
    public ResponseEntity<List<ScheduleItemDto>> schedule(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(teacherWorkspaceService.schedule(caller));
    }
}
