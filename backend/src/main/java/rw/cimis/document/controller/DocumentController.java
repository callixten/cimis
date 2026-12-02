package rw.cimis.document.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.document.domain.EDocumentType;
import rw.cimis.document.dto.DocumentDto;
import rw.cimis.document.service.DocumentService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

@RestController
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @GetMapping("/api/v1/teacher/documents")
    public ResponseEntity<PageResponseDto<DocumentDto>> mine(@CurrentUser final CurrentUserContext caller,
            @RequestParam(required = false) final EDocumentType type,
            @RequestParam(defaultValue = "0") final int page, @RequestParam(defaultValue = "20") final int size) {
        return ResponseEntity.ok(documentService.mine(caller, type, page, size));
    }
}
