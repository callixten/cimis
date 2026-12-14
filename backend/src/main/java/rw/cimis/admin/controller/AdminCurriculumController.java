package rw.cimis.admin.controller;

import java.util.List;
import java.util.Locale;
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
import rw.cimis.admin.dto.BulkTopicsRequest;
import rw.cimis.admin.dto.CurriculumVersionDto;
import rw.cimis.admin.dto.CurriculumVersionRequest;
import rw.cimis.admin.dto.OutcomeDto;
import rw.cimis.admin.dto.OutcomeRequest;
import rw.cimis.admin.dto.SyllabusDto;
import rw.cimis.admin.dto.SyllabusRequest;
import rw.cimis.admin.dto.SyllabusTreeDto;
import rw.cimis.admin.dto.TopicDto;
import rw.cimis.admin.dto.TopicRequest;
import rw.cimis.admin.dto.UnitDto;
import rw.cimis.admin.dto.UnitRequest;
import rw.cimis.admin.service.AdminCurriculumService;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/** Curriculum data. Lists are bounded by construction (see the service). SYSTEM_ADMIN only. */
@RestController
@RequestMapping("/api/v1/admin/curriculum")
@RequiredArgsConstructor
public class AdminCurriculumController {

    private final AdminCurriculumService service;

    @GetMapping("/versions")
    public ResponseEntity<List<CurriculumVersionDto>> versions() {
        return ResponseEntity.ok(service.versions());
    }

    @PostMapping("/versions")
    public ResponseEntity<CurriculumVersionDto> createVersion(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final CurriculumVersionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveVersion(caller, null, request));
    }

    @PutMapping("/versions/{id}")
    public ResponseEntity<CurriculumVersionDto> updateVersion(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final CurriculumVersionRequest request) {
        return ResponseEntity.ok(service.saveVersion(caller, id, request));
    }

    @GetMapping("/versions/{versionId}/syllabi")
    public ResponseEntity<List<SyllabusDto>> syllabi(@PathVariable final UUID versionId) {
        return ResponseEntity.ok(service.syllabi(versionId));
    }

    @GetMapping("/syllabi/{id}/tree")
    public ResponseEntity<SyllabusTreeDto> tree(@PathVariable final UUID id) {
        return ResponseEntity.ok(service.tree(id));
    }

    @PostMapping("/syllabi")
    public ResponseEntity<SyllabusDto> createSyllabus(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final SyllabusRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveSyllabus(caller, null, request));
    }

    @PutMapping("/syllabi/{id}")
    public ResponseEntity<SyllabusDto> updateSyllabus(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final SyllabusRequest request) {
        return ResponseEntity.ok(service.saveSyllabus(caller, id, request));
    }

    @PostMapping("/units")
    public ResponseEntity<UnitDto> createUnit(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final UnitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveUnit(caller, null, request));
    }

    @PutMapping("/units/{id}")
    public ResponseEntity<UnitDto> updateUnit(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final UnitRequest request) {
        return ResponseEntity.ok(service.saveUnit(caller, id, request));
    }

    @PostMapping("/topics")
    public ResponseEntity<TopicDto> createTopic(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final TopicRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveTopic(caller, null, request));
    }

    /** Several lessons for one unit at once, numbered after its last lesson. */
    @PostMapping("/units/{unitId}/topics/bulk")
    public ResponseEntity<List<TopicDto>> addTopics(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID unitId, @RequestBody @Valid final BulkTopicsRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addTopics(caller, unitId, request));
    }

    @PutMapping("/topics/{id}")
    public ResponseEntity<TopicDto> updateTopic(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final TopicRequest request) {
        return ResponseEntity.ok(service.saveTopic(caller, id, request));
    }

    @PostMapping("/outcomes")
    public ResponseEntity<OutcomeDto> createOutcome(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final OutcomeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveOutcome(caller, null, request));
    }

    @PutMapping("/outcomes/{id}")
    public ResponseEntity<OutcomeDto> updateOutcome(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final OutcomeRequest request) {
        return ResponseEntity.ok(service.saveOutcome(caller, id, request));
    }

    /** {@code kind}: versions, syllabi, units, topics or outcomes. */
    @PostMapping("/{kind}/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final String kind, @PathVariable final UUID id) {
        service.setActive(caller, kind(kind), id, false);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{kind}/{id}/activate")
    public ResponseEntity<Void> activate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final String kind, @PathVariable final UUID id) {
        service.setActive(caller, kind(kind), id, true);
        return ResponseEntity.noContent().build();
    }

    private static AdminCurriculumService.Kind kind(final String value) {
        try {
            return AdminCurriculumService.Kind.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (final IllegalArgumentException ex) {
            throw new ResourceNotFoundException("No curriculum list called '" + value + "'.");
        }
    }
}
