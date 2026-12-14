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
import rw.cimis.admin.dto.ResetPasswordRequest;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.school.dto.CopyResultDto;
import rw.cimis.school.dto.CreateStaffRequest;
import rw.cimis.school.dto.StaffDto;
import rw.cimis.school.dto.UpdateStaffRequest;
import rw.cimis.school.service.SchoolStaffService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.domain.EStaffPosition;
import rw.cimis.security.model.CurrentUserContext;

/** Teachers and DOS of the caller's school. HEAD_TEACHER (route table: /api/v1/school/**). */
@RestController
@RequestMapping("/api/v1/school/teachers")
@RequiredArgsConstructor
public class SchoolStaffController {

    private final SchoolStaffService service;

    @GetMapping
    public ResponseEntity<PageResponseDto<StaffDto>> search(@CurrentUser final CurrentUserContext caller,
            @RequestParam(required = false) final String q,
            @RequestParam(required = false) final EStaffPosition position,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "20") final int size) {
        return ResponseEntity.ok(service.search(caller, q, position, page, size));
    }

    @PostMapping
    public ResponseEntity<StaffDto> create(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final CreateStaffRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(caller, request));
    }

    /** Brings last year's staff onto the roster of the year selected in the header's year switch. */
    @PostMapping("/copy-from-last-year")
    public ResponseEntity<CopyResultDto> copyFromLastYear(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(service.copyFromLastYear(caller));
    }

    /** Takes a staff member off the selected year's roster; the account stays. */
    @PostMapping("/{id}/leave-year")
    public ResponseEntity<Void> leaveYear(@CurrentUser final CurrentUserContext caller, @PathVariable final UUID id) {
        service.leaveYear(caller, id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<StaffDto> update(@CurrentUser final CurrentUserContext caller, @PathVariable final UUID id,
            @RequestBody @Valid final UpdateStaffRequest request) {
        return ResponseEntity.ok(service.update(caller, id, request));
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<StaffDto> resetPassword(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final ResetPasswordRequest request) {
        return ResponseEntity.ok(service.resetPassword(caller, id, request.temporaryPassword()));
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<StaffDto> deactivate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(service.setActive(caller, id, false));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<StaffDto> activate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(service.setActive(caller, id, true));
    }
}
