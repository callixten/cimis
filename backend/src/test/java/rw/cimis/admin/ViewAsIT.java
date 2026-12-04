package rw.cimis.admin;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import rw.cimis.AbstractIntegrationTest;
import rw.cimis.ApiClient;

/**
 * A System Administrator viewing as a level gets that level's role and scope outside /admin and
 * /auth, while every action stays recorded under the administrator's own id.
 */
class ViewAsIT extends AbstractIntegrationTest {

    private static final String SYSADMIN_ID = "40000000-0000-0000-0000-000000000001";
    private static final String KACYIRU = "30000000-0000-0000-0000-000000000001";
    private static final String NYAMIRAMBO = "30000000-0000-0000-0000-000000000002";
    private static final String MATH_P5 = "90000000-0000-0000-0000-000000000001";
    private static final String FRACTIONS = "83000000-0000-0000-0001-000000000003";

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    private ApiClient api;
    private String sysadmin;

    @BeforeEach
    void setUp() {
        api = new ApiClient(rest);
        sysadmin = api.login("sysadmin");
    }

    @Test
    void starting_sets_the_cookie_and_me_reports_the_level() throws Exception {
        final ResponseEntity<String> started = api.post("/api/v1/admin/view-as", sysadmin,
                "{\"level\":\"SCHOOL\",\"orgId\":\"" + KACYIRU + "\"}");
        assertThat(started.getStatusCode()).isEqualTo(HttpStatus.OK);
        final List<String> cookies = started.getHeaders().get(HttpHeaders.SET_COOKIE);
        assertThat(cookies).anyMatch(c -> c.startsWith("cimis_view_as=SCHOOL." + KACYIRU) && c.contains("HttpOnly"));

        final JsonNode me = json(api.call(HttpMethod.GET, "/api/v1/auth/me", sysadmin, school(KACYIRU), null)
                .getBody());
        assertThat(me.get("role").asText()).isEqualTo("SYSTEM_ADMIN");
        assertThat(me.get("viewAs").get("effectiveRole").asText()).isEqualTo("HEAD_TEACHER");
        assertThat(me.get("viewAs").get("orgName").asText()).isEqualTo("GS Kacyiru");
    }

    @Test
    void viewing_as_a_school_validates_its_records_under_the_admins_own_id() throws Exception {
        final String recordId = submitLesson();

        assertThat(api.call(HttpMethod.GET, "/api/v1/teaching-records/pending", sysadmin, null, null)
                .getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(json(api.call(HttpMethod.GET, "/api/v1/teaching-records/pending", sysadmin, school(KACYIRU), null)
                .getBody()).get("totalElements").asInt()).isPositive();

        assertThat(api.call(HttpMethod.POST, "/api/v1/teaching-records/" + recordId + "/validate", sysadmin,
                school(KACYIRU), null).getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(jdbc.queryForObject("SELECT reviewed_by_user_id::text FROM teaching_record WHERE id = ?::uuid",
                String.class, recordId)).isEqualTo(SYSADMIN_ID);
        final var audit = jdbc.queryForMap("""
                SELECT actor_user_id::text AS actor, detail FROM audit_record
                WHERE action = 'TEACHING_RECORD_VALIDATED' AND entity_id = ?::uuid
                """, recordId);
        assertThat(audit.get("actor")).isEqualTo(SYSADMIN_ID);
        assertThat((String) audit.get("detail")).contains("[as Head Teacher / DOS, GS Kacyiru]");
    }

    @Test
    void viewing_as_one_school_cannot_review_another_schools_records() throws Exception {
        final String recordId = submitLesson();
        assertThat(api.call(HttpMethod.POST, "/api/v1/teaching-records/" + recordId + "/validate", sysadmin,
                school(NYAMIRAMBO), null).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void the_admin_panel_keeps_working_while_viewing_as_a_level() {
        assertThat(api.call(HttpMethod.GET, "/api/v1/admin/users", sysadmin, school(KACYIRU), null).getStatusCode())
                .isEqualTo(HttpStatus.OK);
        final ResponseEntity<String> ended = api.call(HttpMethod.DELETE, "/api/v1/admin/view-as", sysadmin,
                school(KACYIRU), null);
        assertThat(ended.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(ended.getHeaders().get(HttpHeaders.SET_COOKIE)).anyMatch(c -> c.startsWith("cimis_view_as=;"));
    }

    @Test
    void an_unknown_or_malformed_unit_falls_back_to_the_plain_administrator() {
        assertThat(api.call(HttpMethod.GET, "/api/v1/teaching-records/pending", sysadmin,
                "SCHOOL.30000000-0000-0000-0000-0000000000ff", null).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(api.call(HttpMethod.GET, "/api/v1/teaching-records/pending", sysadmin, "SCHOOL.not-a-uuid", null)
                .getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(api.post("/api/v1/admin/view-as", sysadmin,
                "{\"level\":\"SCHOOL\",\"orgId\":\"30000000-0000-0000-0000-0000000000ff\"}").getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(api.post("/api/v1/admin/view-as", sysadmin, "{\"level\":\"DISTRICT\"}").getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void a_deactivated_school_ends_the_view_on_the_next_request() {
        assertThat(api.call(HttpMethod.GET, "/api/v1/teaching-records/pending", sysadmin, school(NYAMIRAMBO), null)
                .getStatusCode()).isEqualTo(HttpStatus.OK);
        // A school with active accounts cannot be deactivated.
        assertThat(api.post("/api/v1/admin/org/SCHOOL/" + NYAMIRAMBO + "/deactivate", sysadmin, null).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        jdbc.update("UPDATE app_user SET state = 'INACTIVE' WHERE school_id = ?::uuid", NYAMIRAMBO);
        assertThat(api.post("/api/v1/admin/org/SCHOOL/" + NYAMIRAMBO + "/deactivate", sysadmin, null).getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(api.call(HttpMethod.GET, "/api/v1/teaching-records/pending", sysadmin, school(NYAMIRAMBO), null)
                .getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private String submitLesson() throws Exception {
        final String teacher = api.login("uwimana.marie");
        return json(api.post("/api/v1/teaching-records", teacher, """
                {"assignmentId":"%s","topicId":"%s","taughtOn":"2026-12-02","periods":2,
                 "contentCovered":"Adding fractions with unlike denominators"}
                """.formatted(MATH_P5, FRACTIONS)).getBody()).get("id").asText();
    }

    private static String school(final String id) {
        return "SCHOOL." + id;
    }

    private JsonNode json(final String body) throws Exception {
        return objectMapper.readTree(body);
    }
}
