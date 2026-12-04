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
import rw.cimis.admin.dto.OrgOptionDto;
import rw.cimis.admin.dto.OrgUnitDto;
import rw.cimis.admin.dto.OrgUnitRequest;
import rw.cimis.admin.service.AdminOrgService;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.admin.dto.OrgUnitFilter;
import rw.cimis.organization.domain.EOrgUnit;
import rw.cimis.security.model.CurrentUserContext;

/**
 * Provinces (read-only), districts, sectors and schools. {@code level} is PROVINCE, DISTRICT,
 * SECTOR or SCHOOL.
 * SYSTEM_ADMIN only (route table: /api/v1/admin/**).
 */
@RestController
@RequestMapping("/api/v1/admin/org")
@RequiredArgsConstructor
public class AdminOrgController {

    private final AdminOrgService service;

    @GetMapping("/{level}")
    public ResponseEntity<PageResponseDto<OrgUnitDto>> search(@PathVariable final EOrgUnit level,
            @RequestParam(required = false) final String q,
            @RequestParam(required = false) final UUID provinceId,
            @RequestParam(required = false) final UUID districtId,
            @RequestParam(required = false) final UUID sectorId,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "20") final int size) {
        return ResponseEntity.ok(service.search(level, new OrgUnitFilter(q, provinceId, districtId, sectorId),
                page, size));
    }

    /** Active units for pickers; bounded by the parent (see the service). */
    @GetMapping("/{level}/lookup")
    public ResponseEntity<List<OrgOptionDto>> lookup(@PathVariable final EOrgUnit level,
            @RequestParam(required = false) final UUID parentId) {
        return ResponseEntity.ok(service.lookup(level, parentId));
    }

    @PostMapping("/{level}")
    public ResponseEntity<OrgUnitDto> create(@CurrentUser final CurrentUserContext caller,
            @PathVariable final EOrgUnit level, @RequestBody @Valid final OrgUnitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(caller, level, request));
    }

    @PutMapping("/{level}/{id}")
    public ResponseEntity<OrgUnitDto> update(@CurrentUser final CurrentUserContext caller,
            @PathVariable final EOrgUnit level, @PathVariable final UUID id,
            @RequestBody @Valid final OrgUnitRequest request) {
        return ResponseEntity.ok(service.update(caller, level, id, request));
    }

    @PostMapping("/{level}/{id}/deactivate")
    public ResponseEntity<OrgUnitDto> deactivate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final EOrgUnit level, @PathVariable final UUID id) {
        return ResponseEntity.ok(service.setActive(caller, level, id, false));
    }

    @PostMapping("/{level}/{id}/activate")
    public ResponseEntity<OrgUnitDto> activate(@CurrentUser final CurrentUserContext caller,
            @PathVariable final EOrgUnit level, @PathVariable final UUID id) {
        return ResponseEntity.ok(service.setActive(caller, level, id, true));
    }
}
