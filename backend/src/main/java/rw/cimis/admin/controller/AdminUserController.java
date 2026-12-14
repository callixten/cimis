package rw.cimis.admin.controller;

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
import rw.cimis.admin.dto.AdminUserDto;
import rw.cimis.admin.dto.BulkResetPasswordRequest;
import rw.cimis.admin.dto.BulkResetResultDto;
import rw.cimis.admin.dto.CreateUserRequest;
import rw.cimis.admin.dto.ResetPasswordRequest;
import rw.cimis.admin.dto.RoleDto;
import rw.cimis.admin.dto.UpdateUserRequest;
import rw.cimis.admin.service.AdminUserService;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.domain.EUserRole;
import rw.cimis.security.model.CurrentUserContext;

/** Accounts and roles. SYSTEM_ADMIN only (route table: /api/v1/admin/**). */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService service;

    @GetMapping("/users")
    public ResponseEntity<PageResponseDto<AdminUserDto>> search(@RequestParam(required = false) final String q,
            @RequestParam(required = false) final EUserRole role,
            @RequestParam(required = false) final EEntityState state,
            @RequestParam(required = false) final UUID districtId,
            @RequestParam(required = false) final UUID sectorId,
            @RequestParam(required = false) final UUID schoolId,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "20") final int size) {
        return ResponseEntity.ok(service.search(q, role, state, districtId, sectorId, schoolId, page, size));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<AdminUserDto> get(@PathVariable final UUID id) {
        return ResponseEntity.ok(service.get(id));
    }

    @PostMapping("/users")
    public ResponseEntity<AdminUserDto> create(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(caller, request));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<AdminUserDto> update(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final UpdateUserRequest request) {
        return ResponseEntity.ok(service.update(caller, id, request));
    }

    @PostMapping("/users/{id}/reset-password")
    public ResponseEntity<AdminUserDto> resetPassword(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final ResetPasswordRequest request) {
        return ResponseEntity.ok(service.resetPassword(caller, id, request.temporaryPassword(),
                request.mustChangeOrDefault()));
    }

    /** One temporary password for every active account of a level, optionally within an area. */
    @PostMapping("/users/reset-password")
    public ResponseEntity<BulkResetResultDto> resetPasswords(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final BulkResetPasswordRequest request) {
        return ResponseEntity.ok(service.resetPasswords(caller, request));
    }

    @PostMapping("/users/{id}/deactivate")
    public ResponseEntity<AdminUserDto> deactivate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(service.setActive(caller, id, false));
    }

    @PostMapping("/users/{id}/activate")
    public ResponseEntity<AdminUserDto> activate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(service.setActive(caller, id, true));
    }

    @PostMapping("/users/{id}/unlock")
    public ResponseEntity<AdminUserDto> unlock(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(service.unlock(caller, id));
    }

    /** The six fixed roles; bounded by construction. */
    @GetMapping("/roles")
    public ResponseEntity<List<RoleDto>> roles() {
        return ResponseEntity.ok(service.roles());
    }
}
