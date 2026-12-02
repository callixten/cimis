package rw.cimis.teaching.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.teaching.dto.CreateTeachingRecordRequest;
import rw.cimis.teaching.dto.RejectTeachingRecordRequest;
import rw.cimis.teaching.dto.TeachingRecordDto;
import rw.cimis.teaching.service.TeachingRecordService;

@RestController
@RequestMapping("/api/v1/teaching-records")
@RequiredArgsConstructor
public class TeachingRecordController {

    private final TeachingRecordService teachingRecordService;

    @PostMapping
    public ResponseEntity<TeachingRecordDto> record(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final CreateTeachingRecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teachingRecordService.record(caller, request));
    }

    @GetMapping("/mine")
    public ResponseEntity<PageResponseDto<TeachingRecordDto>> mine(@CurrentUser final CurrentUserContext caller,
            @RequestParam(defaultValue = "0") final int page, @RequestParam(defaultValue = "20") final int size) {
        return ResponseEntity.ok(teachingRecordService.mine(caller, page, size));
    }

    @GetMapping("/pending")
    public ResponseEntity<PageResponseDto<TeachingRecordDto>> pending(@CurrentUser final CurrentUserContext caller,
            @RequestParam(defaultValue = "0") final int page, @RequestParam(defaultValue = "20") final int size) {
        return ResponseEntity.ok(teachingRecordService.pending(caller, page, size));
    }

    @PostMapping("/{id}/validate")
    public ResponseEntity<TeachingRecordDto> validate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id) {
        return ResponseEntity.ok(teachingRecordService.validate(caller, id));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<TeachingRecordDto> reject(@CurrentUser final CurrentUserContext caller,
            @PathVariable final UUID id, @RequestBody @Valid final RejectTeachingRecordRequest request) {
        return ResponseEntity.ok(teachingRecordService.reject(caller, id, request.reason()));
    }
}
