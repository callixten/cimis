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
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import rw.cimis.admin.dto.LevelDto;
import rw.cimis.admin.dto.LevelRequest;
import rw.cimis.admin.service.AdminLevelService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/**
 * Education levels. Bounded by construction (a handful). SYSTEM_ADMIN and NATIONAL_ADMIN
 * (route table: /api/v1/admin/academic/**).
 */
@RestController
@RequestMapping("/api/v1/admin/academic/levels")
@RequiredArgsConstructor
public class AdminLevelController {

    private final AdminLevelService service;

    @GetMapping
    public ResponseEntity<List<LevelDto>> levels() {
        return ResponseEntity.ok(service.levels());
    }

    @PostMapping
    public ResponseEntity<LevelDto> create(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final LevelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(caller, null, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LevelDto> update(@CurrentUser final CurrentUserContext caller, @PathVariable final UUID id,
            @RequestBody @Valid final LevelRequest request) {
        return ResponseEntity.ok(service.save(caller, id, request));
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@CurrentUser final CurrentUserContext caller, @PathVariable final UUID id) {
        service.setActive(caller, id, false);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<Void> activate(@CurrentUser final CurrentUserContext caller, @PathVariable final UUID id) {
        service.setActive(caller, id, true);
        return ResponseEntity.noContent().build();
    }
}
