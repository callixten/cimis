package rw.cimis.security.service;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.security.config.SecurityProperties;
import rw.cimis.security.domain.EOrgLevel;
import rw.cimis.security.domain.EUserRole;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.model.ViewAsScope;

/**
 * Lets a System Administrator see and act as a National, District, Sector or School user.
 *
 * <p>The choice travels in an httpOnly cookie ({@code app.security.cookie.view-as-name}) next to
 * the session cookie. The session token is never re-issued, so {@code token_version} revocation
 * works unchanged. The rules that keep this safe:
 *
 * <ul>
 *   <li><b>Only a SYSTEM_ADMIN token is ever changed by the cookie.</b> For any other role
 *       {@link #fromRequest} ignores it, so planting the cookie grants nothing.
 *   <li><b>The unit is re-resolved on every request</b> ({@link ViewAsScopeLookup}, cached and
 *       evicted on organisation edits). An unknown or deactivated unit falls back to the plain
 *       System Administrator context.
 *   <li><b>The user id never changes.</b> Reviews, the reviewer-not-submitter rule and the audit
 *       trail all record the real administrator; {@code AuditService} adds the level to the detail.
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ViewAsService {

    private static final char SEPARATOR = '.';

    private final ViewAsScopeLookup scopeLookup;
    private final SecurityProperties properties;
    private final AuditService auditService;

    /** The level this request is viewing as, or empty when the caller acts as themselves. */
    public Optional<ViewAsScope> fromRequest(final CurrentUserContext caller, final HttpServletRequest request) {
        if (caller == null || caller.role() != EUserRole.SYSTEM_ADMIN || request.getCookies() == null) {
            return Optional.empty();
        }
        final String name = properties.getCookie().getViewAsName();
        return Arrays.stream(request.getCookies())
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(value -> value != null && !value.isBlank())
                .findFirst()
                .flatMap(this::parse);
    }

    /** Validates the target and records that the administrator started viewing as it. */
    @Transactional
    public ViewAsScope start(final CurrentUserContext caller, final EOrgLevel level, final UUID orgId) {
        if (level != EOrgLevel.NATIONAL && orgId == null) {
            throw new BusinessRuleException("Choose the " + level.name().toLowerCase() + " to view.");
        }
        final ViewAsScope scope = scopeLookup.lookup(level, level == EOrgLevel.NATIONAL ? null : orgId);
        if (scope == null) {
            throw new ResourceNotFoundException("That " + level.name().toLowerCase()
                    + " does not exist or has been deactivated. Choose another one.");
        }
        auditService.record(caller.userId(), "VIEW_AS_STARTED", tableFor(level), scope.orgId(), scope.label());
        log.info("[Security] - VIEW_AS_STARTED: user: {}, as: {}", caller.username(), scope.label());
        return scope;
    }

    @Transactional
    public void end(final CurrentUserContext caller) {
        auditService.record(caller.userId(), "VIEW_AS_ENDED", "app_user", caller.userId(), null);
    }

    /** The cookie value for a scope: {@code SCHOOL.<uuid>}, or {@code NATIONAL}. */
    public static String cookieValue(final ViewAsScope scope) {
        return scope.orgId() == null ? scope.level().name() : scope.level().name() + SEPARATOR + scope.orgId();
    }

    private Optional<ViewAsScope> parse(final String value) {
        try {
            final int dot = value.indexOf(SEPARATOR);
            final EOrgLevel level = EOrgLevel.valueOf(dot < 0 ? value : value.substring(0, dot));
            final UUID orgId = dot < 0 ? null : UUID.fromString(value.substring(dot + 1));
            if (level != EOrgLevel.NATIONAL && orgId == null) {
                return Optional.empty();
            }
            return Optional.ofNullable(scopeLookup.lookup(level, level == EOrgLevel.NATIONAL ? null : orgId));
        } catch (final IllegalArgumentException ex) {
            log.debug("[Security] - VIEW_AS_COOKIE_IGNORED: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    private static String tableFor(final EOrgLevel level) {
        return switch (level) {
            case NATIONAL -> "app_user";
            case DISTRICT -> "district";
            case SECTOR -> "sector";
            case SCHOOL -> "school";
        };
    }
}
