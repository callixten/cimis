package rw.cimis.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import rw.cimis.AbstractIntegrationTest;
import rw.cimis.ApiClient;

/**
 * There is no Spring Security in this stack, so nothing in the framework will notice if one of
 * these properties of JwtAuthFilter / RouteAuthorization regresses. Each is asserted directly.
 */
class AuthSecurityIT extends AbstractIntegrationTest {

    private static final String TEACHER = "uwimana.marie";
    private static final String TEACHER_ID = "40000000-0000-0000-0000-000000000006";

    @Autowired
    private TestRestTemplate rest;

    private ApiClient api;

    @BeforeEach
    void setUp() {
        api = new ApiClient(rest);
    }

    @Test
    void no_token_is_401_even_for_a_path_that_does_not_exist() {
        assertThat(api.get("/api/v1/teacher/dashboard", null).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(api.get("/api/v1/no-such-thing", null).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void unsigned_token_is_rejected() {
        final String header = b64("{\"alg\":\"none\"}");
        final String payload = b64("{\"sub\":\"" + TEACHER + "\",\"userId\":\"" + TEACHER_ID
                + "\",\"role\":\"TEACHER\",\"tokenVersion\":0}");
        assertThat(api.get("/api/v1/teacher/dashboard", header + "." + payload + ".").getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void token_signed_with_another_key_is_rejected() {
        final String forged = Jwts.builder().subject(TEACHER).claim("userId", TEACHER_ID).claim("role", "SYSTEM_ADMIN")
                .claim("tokenVersion", 0)
                .signWith(Keys.hmacShaKeyFor("an-attacker-chosen-key-of-32-bytes!!".getBytes(StandardCharsets.UTF_8)))
                .compact();
        assertThat(api.get("/api/v1/auth/me", forged).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void wrong_password_is_401_with_the_generic_message() {
        final var response = api.post("/api/v1/auth/login", null,
                "{\"username\":\"" + TEACHER + "\",\"password\":\"wrong\"}");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).contains("Invalid username or password");
    }

    @Test
    void account_locks_after_five_failures() {
        for (int i = 0; i < 5; i++) {
            api.post("/api/v1/auth/login", null, "{\"username\":\"" + TEACHER + "\",\"password\":\"wrong\"}");
        }
        final var response = api.post("/api/v1/auth/login", null,
                "{\"username\":\"" + TEACHER + "\",\"password\":\"" + ApiClient.PASSWORD + "\"}");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).contains("Too many failed attempts");
    }

    @Test
    void roles_reach_only_their_routes() {
        final String teacher = api.login(TEACHER);
        final String headTeacher = api.login("ht.kacyiru");

        assertThat(api.get("/api/v1/teacher/dashboard", teacher).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(api.get("/api/v1/teaching-records/pending", teacher).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(api.get("/api/v1/teacher/dashboard", headTeacher).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(api.get("/api/v1/teaching-records/pending", headTeacher).getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    void an_authenticated_call_to_an_unlisted_route_fails_closed() {
        final String admin = api.login("sysadmin");
        assertThat(api.get("/api/v1/something-new", admin).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(api.call(HttpMethod.DELETE, "/api/v1/teaching-records/x", admin, null).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    /** The view-as cookie changes only a SYSTEM_ADMIN token; planted on anyone else it grants nothing. */
    @Test
    void a_view_as_cookie_grants_nothing_to_other_roles() throws Exception {
        final String kacyiru = "SCHOOL.30000000-0000-0000-0000-000000000001";
        final String teacher = api.login(TEACHER);
        assertThat(api.call(HttpMethod.GET, "/api/v1/teaching-records/pending", teacher, kacyiru, null)
                .getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(api.call(HttpMethod.GET, "/api/v1/admin/users", api.login("national"), "NATIONAL", null)
                .getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        // Another school's head teacher still sees only their own queue.
        final var pending = api.call(HttpMethod.GET, "/api/v1/teaching-records/pending",
                api.login("ht.nyamirambo"), kacyiru, null);
        assertThat(pending.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(pending.getBody()).contains("\"totalElements\":0");

        // Only the System Administrator may start one.
        assertThat(api.post("/api/v1/admin/view-as", teacher,
                "{\"level\":\"SCHOOL\",\"orgId\":\"30000000-0000-0000-0000-000000000001\"}").getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void changing_the_password_revokes_existing_tokens() {
        final String old = api.login(TEACHER);
        final var changed = api.post("/api/v1/auth/change-password", old,
                "{\"currentPassword\":\"" + ApiClient.PASSWORD + "\",\"newPassword\":\"A-new-passw0rd\"}");
        assertThat(changed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(api.get("/api/v1/auth/me", old).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void responses_carry_the_security_headers() {
        final var response = api.get("/api/v1/teacher/dashboard", null);
        assertThat(response.getHeaders().getFirst("X-Content-Type-Options")).isEqualTo("nosniff");
        assertThat(response.getHeaders().getFirst("X-Frame-Options")).isEqualTo("DENY");
        assertThat(response.getHeaders().getFirst("Cache-Control")).isEqualTo("no-store");
    }

    private static String b64(final String json) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }
}
