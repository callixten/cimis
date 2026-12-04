package rw.cimis.security.service;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import rw.cimis.security.config.SecurityProperties;

/**
 * Writes the session and view-as cookies, which share their attributes.
 *
 * <p>httpOnly so JavaScript (and an XSS flaw) cannot read them; SameSite=Strict so they are never
 * attached cross-site, which is what removes the need for CSRF tokens.
 */
@Component
@RequiredArgsConstructor
public class SessionCookies {

    private final SecurityProperties properties;

    public void setSession(final HttpServletResponse response, final String token) {
        set(response, properties.getCookie().getName(), token, properties.getJwt().getExpirationSeconds());
    }

    public void clearSession(final HttpServletResponse response) {
        set(response, properties.getCookie().getName(), "", 0);
    }

    /** Lives no longer than a session, so a stale choice never outlasts the sign-in. */
    public void setViewAs(final HttpServletResponse response, final String value) {
        set(response, properties.getCookie().getViewAsName(), value, properties.getJwt().getExpirationSeconds());
    }

    public void clearViewAs(final HttpServletResponse response) {
        set(response, properties.getCookie().getViewAsName(), "", 0);
    }

    private void set(final HttpServletResponse response, final String name, final String value,
            final long maxAgeSeconds) {
        final ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(properties.getCookie().isSecure())
                .sameSite("Strict")
                .path("/")
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
