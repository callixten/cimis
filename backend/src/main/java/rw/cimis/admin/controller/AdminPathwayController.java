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
import rw.cimis.admin.dto.CombinationDto;
import rw.cimis.admin.dto.CombinationRequest;
import rw.cimis.admin.dto.PathwayDto;
import rw.cimis.admin.dto.PathwayRequest;
import rw.cimis.admin.service.AdminPathwayService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/**
 * The pathway and combination catalogue. Lists are bounded by construction (see the service).
 * SYSTEM_ADMIN and NATIONAL_ADMIN (route table: /api/v1/admin/academic/**).
 */
@RestController
@RequestMapping("/api/v1/admin/academic")
@RequiredArgsConstructor
public class AdminPathwayController {

    private final AdminPathwayService service;

    @GetMapping("/pathways")
    public ResponseEntity<List<PathwayDto>> pathways() {
        return ResponseEntity.ok(service.pathways());
    }

    @PostMapping("/pathways")
    public ResponseEntity<PathwayDto> createPathway(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final PathwayRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.savePathway(caller, null, request));
    }

    @PutMapping("/pathways/{id}")
    public ResponseEntity<PathwayDto> updatePathway(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final PathwayRequest request) {
        return ResponseEntity.ok(service.savePathway(caller, id, request));
    }

    @GetMapping("/combinations")
    public ResponseEntity<List<CombinationDto>> combinations(@RequestParam(required = false) final UUID pathwayId) {
        return ResponseEntity.ok(service.combinations(pathwayId));
    }

    @PostMapping("/combinations")
    public ResponseEntity<CombinationDto> createCombination(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final CombinationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveCombination(caller, null, request));
    }

    @PutMapping("/combinations/{id}")
    public ResponseEntity<CombinationDto> updateCombination(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final CombinationRequest request) {
        return ResponseEntity.ok(service.saveCombination(caller, id, request));
    }

    @PostMapping("/pathways/{id}/deactivate")
    public ResponseEntity<Void> deactivatePathway(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        service.setActive(caller, true, id, false);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/pathways/{id}/activate")
    public ResponseEntity<Void> activatePathway(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        service.setActive(caller, true, id, true);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/combinations/{id}/deactivate")
    public ResponseEntity<Void> deactivateCombination(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        service.setActive(caller, false, id, false);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/combinations/{id}/activate")
    public ResponseEntity<Void> activateCombination(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        service.setActive(caller, false, id, true);
        return ResponseEntity.noContent().build();
    }
}
