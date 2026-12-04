package rw.cimis.admin.controller;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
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
import rw.cimis.admin.dto.AuditRecordDto;
import rw.cimis.admin.dto.SettingDto;
import rw.cimis.admin.dto.SettingsDto;
import rw.cimis.admin.dto.SystemStatusDto;
import rw.cimis.admin.dto.UpdateSettingRequest;
import rw.cimis.admin.service.AdminSystemService;
import rw.cimis.admin.service.SettingsService;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

/** Configuration, system operations and the audit trail. SYSTEM_ADMIN only. */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminSystemController {

    private final SettingsService settingsService;
    private final AdminSystemService systemService;

    @GetMapping("/settings")
    public ResponseEntity<SettingsDto> settings() {
        return ResponseEntity.ok(settingsService.all());
    }

    @PutMapping("/settings/{key}")
    public ResponseEntity<SettingDto> updateSetting(@CurrentUser final CurrentUserContext caller,
            @PathVariable final String key, @RequestBody @Valid final UpdateSettingRequest request) {
        return ResponseEntity.ok(settingsService.update(caller, key, request.value()));
    }

    @GetMapping("/system/status")
    public ResponseEntity<SystemStatusDto> status() {
        return ResponseEntity.ok(systemService.status());
    }

    @PostMapping("/system/caches/clear")
    public ResponseEntity<Void> clearCaches(@CurrentUser final CurrentUserContext caller) {
        systemService.clearCaches(caller);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/system/sessions/revoke-all")
    public ResponseEntity<Map<String, Integer>> revokeAllSessions(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(Map.of("revoked", systemService.revokeAllSessions(caller)));
    }

    @GetMapping("/audit")
    public ResponseEntity<PageResponseDto<AuditRecordDto>> audit(@RequestParam(required = false) final String actor,
            @RequestParam(required = false) final String action,
            @RequestParam(required = false) final String entityType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate to,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "25") final int size) {
        return ResponseEntity.ok(systemService.audit(actor, action, entityType, from, to, page, size));
    }
}
