package rw.cimis.security.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.config.SecurityProperties;
import rw.cimis.security.dto.AuthUserDto;
import rw.cimis.security.dto.ChangePasswordRequest;
import rw.cimis.security.dto.LoginRequest;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.service.AuthService;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SecurityProperties properties;

    @PostMapping("/login")
    public ResponseEntity<AuthUserDto> login(@RequestBody @Valid final LoginRequest request,
            final HttpServletResponse response) {
        final AuthService.LoginResult result = authService.login(request.username(), request.password());
        setSessionCookie(response, result.token(), properties.getJwt().getExpirationSeconds());
        return ResponseEntity.ok(result.user());
    }

    /** Public: must clear the cookie even when the token is expired or missing. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(final HttpServletResponse response) {
        setSessionCookie(response, "", 0);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<AuthUserDto> me(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(authService.currentUser(caller.userId()));
    }

    @PostMapping("/change-password")
    public ResponseEntity<AuthUserDto> changePassword(@CurrentUser final CurrentUserContext caller,
            @RequestBody @Valid final ChangePasswordRequest request, final HttpServletResponse response) {
        final AuthService.LoginResult result = authService.changePassword(
                caller.userId(), request.currentPassword(), request.newPassword());
        setSessionCookie(response, result.token(), properties.getJwt().getExpirationSeconds());
        return ResponseEntity.ok(result.user());
    }

    /**
     * httpOnly so JavaScript (and an XSS flaw) cannot read the session; SameSite=Strict so it is
     * never attached cross-site, which is what removes the need for CSRF tokens.
     */
    private void setSessionCookie(final HttpServletResponse response, final String value, final long maxAgeSeconds) {
        final ResponseCookie cookie = ResponseCookie.from(properties.getCookie().getName(), value)
                .httpOnly(true)
                .secure(properties.getCookie().isSecure())
                .sameSite("Strict")
                .path("/")
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
