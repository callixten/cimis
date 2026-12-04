package rw.cimis.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.dto.ViewAsDto;
import rw.cimis.security.dto.ViewAsRequest;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.model.ViewAsScope;
import rw.cimis.security.service.SessionCookies;
import rw.cimis.security.service.ViewAsService;

/**
 * Starts and ends "view as" for a System Administrator. Under /admin, so it always sees the real
 * caller and can be ended from any level.
 */
@RestController
@RequestMapping("/api/v1/admin/view-as")
@RequiredArgsConstructor
public class AdminViewAsController {

    private final ViewAsService viewAsService;
    private final SessionCookies cookies;

    @PostMapping
    public ResponseEntity<ViewAsDto> start(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final ViewAsRequest request, final HttpServletResponse response) {
        final ViewAsScope scope = viewAsService.start(caller, request.level(), request.orgId());
        cookies.setViewAs(response, ViewAsService.cookieValue(scope));
        return ResponseEntity.ok(ViewAsDto.from(scope));
    }

    @DeleteMapping
    public ResponseEntity<Void> end(@CurrentUser final CurrentUserContext caller, final HttpServletResponse response) {
        viewAsService.end(caller);
        cookies.clearViewAs(response);
        return ResponseEntity.noContent().build();
    }
}
