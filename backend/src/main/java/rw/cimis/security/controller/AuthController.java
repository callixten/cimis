package rw.cimis.security.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.dto.AuthUserDto;
import rw.cimis.security.dto.ChangePasswordRequest;
import rw.cimis.security.dto.LoginRequest;
import rw.cimis.security.dto.ViewAsDto;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.service.AuthService;
import rw.cimis.security.service.SessionCookies;
import rw.cimis.security.service.ViewAsService;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final ViewAsService viewAsService;
    private final SessionCookies cookies;

    @PostMapping("/login")
    public ResponseEntity<AuthUserDto> login(@RequestBody @Valid final LoginRequest request,
            final HttpServletResponse response) {
        final AuthService.LoginResult result = authService.login(request.username(), request.password());
        cookies.setSession(response, result.token());
        // A fresh sign-in always starts as the person themselves.
        cookies.clearViewAs(response);
        return ResponseEntity.ok(result.user());
    }

    /** Public: must clear the cookies even when the token is expired or missing. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(final HttpServletResponse response) {
        cookies.clearSession(response);
        cookies.clearViewAs(response);
        return ResponseEntity.noContent().build();
    }

    /** Includes the level a System Administrator is viewing as, if any. */
    @GetMapping("/me")
    public ResponseEntity<AuthUserDto> me(@CurrentUser final CurrentUserContext caller,
            final HttpServletRequest request) {
        final AuthUserDto user = authService.currentUser(caller.userId());
        return ResponseEntity.ok(viewAsService.fromRequest(caller, request)
                .map(scope -> user.withViewAs(ViewAsDto.from(scope)))
                .orElse(user));
    }

    @PostMapping("/change-password")
    public ResponseEntity<AuthUserDto> changePassword(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final ChangePasswordRequest request, final HttpServletResponse response) {
        final AuthService.LoginResult result = authService.changePassword(
                caller.userId(), request.currentPassword(), request.newPassword());
        cookies.setSession(response, result.token());
        return ResponseEntity.ok(result.user());
    }
}
