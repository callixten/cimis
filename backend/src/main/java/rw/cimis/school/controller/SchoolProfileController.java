package rw.cimis.school.controller;

import java.io.IOException;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.school.dto.SchoolProfileDto;
import rw.cimis.school.dto.SchoolProfileRequest;
import rw.cimis.school.service.SchoolProfileService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/** The caller's school profile and logo. HEAD_TEACHER (route table: /api/v1/school/**). */
@RestController
@RequestMapping("/api/v1/school/profile")
@RequiredArgsConstructor
public class SchoolProfileController {

    private final SchoolProfileService service;

    @GetMapping
    public ResponseEntity<SchoolProfileDto> get(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(service.get(caller));
    }

    @PutMapping
    public ResponseEntity<SchoolProfileDto> update(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final SchoolProfileRequest request) {
        return ResponseEntity.ok(service.update(caller, request));
    }

    @GetMapping("/logo")
    public ResponseEntity<byte[]> logo(@CurrentUser final CurrentUserContext caller) {
        return service.logo(caller)
                .map(l -> ResponseEntity.ok().contentType(MediaType.parseMediaType(l.contentType()))
                        .cacheControl(CacheControl.noCache()).body(l.data()))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping(path = "/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> saveLogo(@CurrentUser final CurrentUserContext caller,
            @RequestParam("file") final MultipartFile file) {
        try {
            service.saveLogo(caller, file.getContentType(), file.getBytes());
        } catch (IOException e) {
            throw new BusinessRuleException("The image could not be read. Try the upload again.");
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/logo")
    public ResponseEntity<Void> deleteLogo(@CurrentUser final CurrentUserContext caller) {
        service.deleteLogo(caller);
        return ResponseEntity.noContent().build();
    }
}
