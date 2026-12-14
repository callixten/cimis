package rw.cimis.security.config;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import rw.cimis.security.domain.EUserRole;

/**
 * The declarative route table the JWT filter enforces.
 *
 * <p>With no Spring Security there is no {@code @PreAuthorize} to fall back on, so authorization
 * lives here in one readable list. Two rules keep it safe:
 *
 * <ol>
 *   <li><b>Public routes are an explicit allow-list.</b> Anything else needs a valid token,
 *       including paths that match no controller.
 *   <li><b>An authenticated request with no matching rule is denied.</b> A new endpoint under a
 *       prefix nobody listed is a 403 until somebody adds a rule for it.
 * </ol>
 *
 * <p>This table decides <i>which roles</i> reach an endpoint. <i>Which rows</i> they see is
 * decided by {@code OrgScopeService} inside the services - a district administrator passes the
 * rule for a school report, and the scope check then refuses a school in another district.
 *
 * <p>First matching rule wins: specific paths before broad ones.
 */
@Component
public class RouteAuthorization {

    /** Any authenticated role. */
    private static final Set<EUserRole> ANY_ROLE = EnumSet.allOf(EUserRole.class);
    private static final Set<EUserRole> TEACHER = EnumSet.of(EUserRole.TEACHER);
    private static final Set<EUserRole> HEAD_TEACHER = EnumSet.of(EUserRole.HEAD_TEACHER);
    private static final Set<EUserRole> SYSTEM_ADMIN = EnumSet.of(EUserRole.SYSTEM_ADMIN);
    /** Schools and courses are created by the National Administrator as well as the System Administrator. */
    private static final Set<EUserRole> CURRICULUM_ADMINS = EnumSet.of(EUserRole.SYSTEM_ADMIN,
            EUserRole.NATIONAL_ADMIN);

    /** Reachable without a token. Kept deliberately short. */
    private static final List<Route> PUBLIC_ROUTES = List.of(
            new Route("POST", "/api/v1/auth/login"),
            // Logout must work with an expired or missing token: its job is to clear the cookie.
            new Route("POST", "/api/v1/auth/logout"));

    private static final List<Rule> RULES = List.of(
            new Rule("GET", "/api/v1/auth/me", ANY_ROLE),
            new Rule("POST", "/api/v1/auth/change-password", ANY_ROLE),

            // ------------------------------------------------------------ teacher workspace
            // Every endpoint below reads the teacher from the token; none takes a teacher id.
            new Rule("GET", "/api/v1/teacher/dashboard", TEACHER),
            new Rule("GET", "/api/v1/teacher/assignments", TEACHER),
            new Rule("GET", "/api/v1/teacher/assignments/*/syllabus", TEACHER),
            new Rule("GET", "/api/v1/teacher/schedule", TEACHER),
            new Rule("GET", "/api/v1/teacher/documents", TEACHER),
            new Rule("GET", "/api/v1/teacher/assessments", TEACHER),

            // ------------------------------------------------------------ teaching records
            // Recording is the teacher's; validating is the Head Teacher / DOS's. Validation
            // and rejection precede the broader record rules so a teacher can never reach them.
            new Rule("POST", "/api/v1/teaching-records/*/validate", HEAD_TEACHER),
            new Rule("POST", "/api/v1/teaching-records/*/reject", HEAD_TEACHER),
            new Rule("GET", "/api/v1/teaching-records/pending", HEAD_TEACHER),
            new Rule("GET", "/api/v1/teaching-records/mine", TEACHER),
            new Rule("POST", "/api/v1/teaching-records", TEACHER),

            // ------------------------------------------------------------ notifications
            // Always the caller's own; the service filters by the token's user id.
            new Rule("GET", "/api/v1/notifications", ANY_ROLE),
            new Rule("GET", "/api/v1/notifications/unread-count", ANY_ROLE),
            new Rule("POST", "/api/v1/notifications/*/read", ANY_ROLE),

            // ------------------------------------------------------------ academic years
            // The header's year switch: the current year and earlier ones, for every role.
            new Rule("GET", "/api/v1/academic-years", ANY_ROLE),

            // ------------------------------------------------------------ school management
            // A Head Teacher / DOS runs their own school: profile, staff, classes, students and
            // course allocation. No endpoint takes a school id; it comes from the token.
            new Rule(null, "/api/v1/school/**", HEAD_TEACHER),

            // ------------------------------------------------------------ administration
            // Organisation, academic calendar and curriculum are also the National Administrator's.
            new Rule(null, "/api/v1/admin/org/**", CURRICULUM_ADMINS),
            new Rule(null, "/api/v1/admin/academic/**", CURRICULUM_ADMINS),
            new Rule(null, "/api/v1/admin/curriculum/**", CURRICULUM_ADMINS),
            // users, roles, org (districts/sectors/schools/lookup), academic (years, terms,
            // breaks, grades, subjects), curriculum (versions, syllabi, units, topics,
            // outcomes), settings, system (status, caches, sessions), audit, view-as.
            // Always checked against the real role: see keepsRealIdentity.
            new Rule(null, "/api/v1/admin/**", SYSTEM_ADMIN));

    /** Paths that always see the real caller, even while a System Administrator views as a level. */
    private static final List<String> REAL_IDENTITY_PATTERNS = List.of("/api/v1/admin/**", "/api/v1/auth/**");

    /** Reachable while an account must still replace an administrator-set password. */
    private static final List<Route> PASSWORD_CHANGE_ROUTES = List.of(
            new Route("GET", "/api/v1/auth/me"),
            new Route("POST", "/api/v1/auth/change-password"),
            new Route("POST", "/api/v1/auth/logout"));

    private final AntPathMatcher matcher = new AntPathMatcher();

    public boolean isPublic(final String method, final String path) {
        return PUBLIC_ROUTES.stream().anyMatch(route -> route.matches(matcher, method, path));
    }

    public boolean isAllowedWhilePasswordPending(final String method, final String path) {
        return PASSWORD_CHANGE_ROUTES.stream().anyMatch(route -> route.matches(matcher, method, path));
    }

    /** True for the admin panel and auth endpoints, where "view as" never applies. */
    public boolean keepsRealIdentity(final String path) {
        return REAL_IDENTITY_PATTERNS.stream().anyMatch(pattern -> matcher.match(pattern, path));
    }

    /**
     * Whether a caller with this role may call this route.
     *
     * @return false when no rule matches, which is the fail-closed default
     */
    public boolean isAllowed(final EUserRole role, final String method, final String path) {
        if (role == null) {
            return false;
        }
        return RULES.stream()
                .filter(rule -> rule.matches(matcher, method, path))
                .findFirst()
                .map(rule -> rule.roles().contains(role))
                .orElse(false);
    }

    private record Route(String method, String pattern) {
        boolean matches(final AntPathMatcher matcher, final String requestMethod, final String path) {
            return method.equalsIgnoreCase(requestMethod) && matcher.match(pattern, path);
        }
    }

    /** A null {@code method} matches any HTTP method. */
    private record Rule(String method, String pattern, Set<EUserRole> roles) {
        boolean matches(final AntPathMatcher matcher, final String requestMethod, final String path) {
            final boolean methodMatches = method == null || method.equalsIgnoreCase(requestMethod);
            return methodMatches && matcher.match(pattern, path);
        }
    }
}
