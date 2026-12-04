package rw.cimis.security.filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import io.jsonwebtoken.Claims;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rw.cimis.security.config.RouteAuthorization;
import rw.cimis.security.config.SecurityProperties;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.model.CurrentUserHolder;
import rw.cimis.security.service.JwtService;
import rw.cimis.security.service.TokenValidationService;
import rw.cimis.security.service.ViewAsService;

/**
 * Authentication and authorization for every request.
 *
 * <p>Spring Security is deliberately not in this stack, so this one filter owns what the
 * framework normally would. The order of operations below is the security model, and each
 * step exists because skipping it is a known way to be wrong:
 *
 * <ol>
 *   <li><b>Security headers first</b>, so they are present on error responses too.
 *   <li><b>CORS preflight</b> answered before authentication, since a browser sends OPTIONS
 *       without credentials.
 *   <li><b>Public allow-list</b> - a short explicit list, checked by method and path.
 *   <li><b>Token required for everything else</b>, including paths that match no controller.
 *       An unknown path returns 401, not 404: a 404 tells an unauthenticated caller which
 *       endpoints exist.
 *   <li><b>Signature and expiry</b> verified with a pinned algorithm (see {@link JwtService}).
 *   <li><b>Revocation</b> - the token's version claim must still match the user's stored
 *       version, and the account must still be active.
 *   <li><b>View-as</b> - a System Administrator's chosen level replaces role and scope outside
 *       {@code /admin} and {@code /auth} (see {@link ViewAsService}); ignored for other roles.
 *   <li><b>Role check</b> against the route table, which denies anything it has no rule for.
 * </ol>
 *
 * <p>A malformed token never produces a 500. Every failure path writes the same small JSON
 * body and clears the request context in a {@code finally} block - without that clear, a
 * pooled thread would carry one caller's identity into the next request it serves.
 */
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter implements Filter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final TokenValidationService tokenValidationService;
    private final RouteAuthorization routeAuthorization;
    private final SecurityProperties properties;
    private final ViewAsService viewAsService;

    @Override
    public void doFilter(final ServletRequest servletRequest, final ServletResponse servletResponse,
            final FilterChain chain) throws IOException, ServletException {

        final HttpServletRequest request = (HttpServletRequest) servletRequest;
        final HttpServletResponse response = (HttpServletResponse) servletResponse;

        applySecurityHeaders(response);
        applyCors(request, response);

        final String method = request.getMethod();
        final String path = request.getRequestURI();

        // Preflight carries no credentials by design; answer it and stop.
        if ("OPTIONS".equalsIgnoreCase(method)) {
            response.setStatus(HttpStatus.NO_CONTENT.value());
            return;
        }

        if (routeAuthorization.isPublic(method, path)) {
            chain.doFilter(request, response);
            return;
        }

        try {
            final Optional<String> token = extractToken(request);
            if (token.isEmpty()) {
                deny(response, HttpStatus.UNAUTHORIZED, "Authentication required");
                return;
            }

            final Claims claims = jwtService.verify(token.get());
            if (claims == null) {
                deny(response, HttpStatus.UNAUTHORIZED, "Invalid or expired session");
                return;
            }

            final CurrentUserContext context;
            final int tokenVersion;
            try {
                context = jwtService.toContext(claims);
                tokenVersion = jwtService.tokenVersionOf(claims);
            } catch (final IllegalArgumentException | NullPointerException ex) {
                // A well-signed token whose claims are the wrong shape - a rotated secret
                // reused across incompatible versions, or a hand-crafted payload.
                log.debug("[Security] - CLAIM_SHAPE_REJECTED: {}", ex.getMessage());
                deny(response, HttpStatus.UNAUTHORIZED, "Invalid session");
                return;
            }

            if (!tokenValidationService.isTokenCurrent(context.userId(), tokenVersion)) {
                // Password changed, role changed, or the account was disabled since this token
                // was issued.
                deny(response, HttpStatus.UNAUTHORIZED, "Session is no longer valid. Please sign in again.");
                return;
            }

            // An account still on a password an administrator set opens nothing but the
            // form that replaces it. Enforced here rather than left to the
            // client: a screen can be skipped, and the API is reachable without one.
            if (!routeAuthorization.isAllowedWhilePasswordPending(method, path)
                    && tokenValidationService.mustChangePassword(context.userId())) {
                log.info("[Security] - PASSWORD_CHANGE_REQUIRED: user: {}, {} {}",
                        context.username(), method, path);
                deny(response, HttpStatus.FORBIDDEN,
                        "Choose your own password before using the system.");
                return;
            }

            // A System Administrator viewing as a level takes that level's role and scope
            // everywhere except the admin panel and the auth endpoints, which always see the real
            // caller so the panel keeps working and the view can be ended.
            final CurrentUserContext effective = routeAuthorization.keepsRealIdentity(path)
                    ? context
                    : viewAsService.fromRequest(context, request)
                            .map(scope -> context.actingAs(scope.role(), scope.districtId(), scope.sectorId(),
                                    scope.schoolId(), scope.label()))
                            .orElse(context);

            if (!routeAuthorization.isAllowed(effective.role(), method, path)) {
                log.warn("[Security] - ROUTE_DENIED: user: {}, role: {}, {} {}",
                        effective.username(), effective.role(), method, path);
                deny(response, HttpStatus.FORBIDDEN, "You do not have permission to perform this action");
                return;
            }

            CurrentUserHolder.set(effective);
            chain.doFilter(request, response);
        } finally {
            CurrentUserHolder.clear();
        }
    }

    /**
     * Reads the session from the httpOnly cookie, falling back to an Authorization header.
     *
     * <p>The cookie is how the browser authenticates - JavaScript cannot read it, so an XSS
     * flaw in the frontend cannot exfiltrate the session. The header path exists for curl and
     * tests.
     */
    private Optional<String> extractToken(final HttpServletRequest request) {
        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            final String value = header.substring(BEARER_PREFIX.length()).trim();
            if (!value.isEmpty()) {
                return Optional.of(value);
            }
        }
        if (request.getCookies() == null) {
            return Optional.empty();
        }
        final String cookieName = properties.getCookie().getName();
        return Arrays.stream(request.getCookies())
                .filter(cookie -> cookieName.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(value -> value != null && !value.isBlank())
                .findFirst();
    }

    private void applySecurityHeaders(final HttpServletResponse response) {
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "no-referrer");
        // This is a JSON API: it should never be able to load or execute anything.
        response.setHeader("Content-Security-Policy",
                "default-src 'none'; frame-ancestors 'none'; base-uri 'none'; form-action 'none'");
        response.setHeader("Cache-Control", "no-store");
    }

    /**
     * Echoes back only an origin on the configured list.
     *
     * <p>A wildcard is impossible here: the session travels as a cookie, so the response must
     * carry {@code Allow-Credentials: true}, and browsers reject that alongside {@code *}.
     */
    private void applyCors(final HttpServletRequest request, final HttpServletResponse response) {
        final String origin = request.getHeader(HttpHeaders.ORIGIN);
        if (origin == null || !properties.getCors().getAllowedOrigins().contains(origin)) {
            return;
        }
        response.setHeader("Access-Control-Allow-Origin", origin);
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,PATCH,DELETE,OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Authorization,Content-Type");
        response.setHeader("Vary", "Origin");
    }

    private void deny(final HttpServletResponse response, final HttpStatus status, final String message)
            throws IOException {
        if (response.isCommitted()) {
            return;
        }
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(String.format(
                "{\"status\":%d,\"error\":\"%s\",\"message\":\"%s\"}",
                status.value(), status.getReasonPhrase(), message));
    }
}
