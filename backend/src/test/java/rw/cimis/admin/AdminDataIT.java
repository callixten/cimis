package rw.cimis.admin;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import rw.cimis.AbstractIntegrationTest;
import rw.cimis.ApiClient;

/**
 * Curriculum data, organisation units, settings and operations: each edit shows on the next
 * read because progress is computed, never stored.
 */
class AdminDataIT extends AbstractIntegrationTest {

    private static final String MATH_P5 = "90000000-0000-0000-0000-000000000001";
    private static final String FRACTIONS = "83000000-0000-0000-0001-000000000003";
    private static final String GASABO = "10000000-0000-0000-0000-000000000001";
    private static final String KIGALI_CITY = "05000000-0000-0000-0000-000000000001";

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    private ApiClient api;
    private String sysadmin;
    private String teacher;

    @BeforeEach
    void setUp() {
        api = new ApiClient(rest);
        sysadmin = api.login("sysadmin");
        teacher = api.login("uwimana.marie");
    }

    @Test
    void a_topic_edit_moves_the_planned_periods_on_the_next_read() throws Exception {
        final int before = mathSummary().get("plannedPeriods").asInt();
        final Map<String, Object> topic = jdbc.queryForMap(
                "SELECT unit_id::text AS unit, topic_no, title, planned_periods FROM topic WHERE id = ?::uuid",
                FRACTIONS);

        assertThat(api.put("/api/v1/admin/curriculum/topics/" + FRACTIONS, sysadmin, """
                {"unitId":"%s","topicNo":%s,"title":"%s","plannedPeriods":%d,"plannedTermNo":1}
                """.formatted(topic.get("unit"), topic.get("topic_no"), topic.get("title"),
                ((Number) topic.get("planned_periods")).intValue() + 2)).getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(mathSummary().get("plannedPeriods").asInt()).isEqualTo(before + 2);
        assertThat(json(api.get("/api/v1/admin/audit?action=TOPIC_", sysadmin).getBody()).get("totalElements")
                .asInt()).isEqualTo(1);
    }

    @Test
    void the_syllabus_tree_comes_back_in_teaching_order() throws Exception {
        final String syllabusId = jdbc.queryForObject(
                "SELECT syllabus_id::text FROM teaching_assignment WHERE id = ?::uuid", String.class, MATH_P5);
        final JsonNode tree = json(api.get("/api/v1/admin/curriculum/syllabi/" + syllabusId + "/tree", sysadmin)
                .getBody());
        assertThat(tree.get("units").size()).isPositive();
        assertThat(tree.get("units").get(0).get("unit").get("unitNo").asInt()).isEqualTo(1);
    }

    @Test
    void request_validation_and_constraints_give_readable_errors() {
        final String yearId = jdbc.queryForObject("SELECT id::text FROM academic_year LIMIT 1", String.class);
        assertThat(api.post("/api/v1/admin/academic/terms", sysadmin, """
                {"academicYearId":"%s","termNo":4,"name":"Term 4","startDate":"2027-08-01","endDate":"2027-09-01"}
                """.formatted(yearId)).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        // Overlaps Term 1 of the seed.
        assertThat(api.post("/api/v1/admin/academic/terms", sysadmin, """
                {"academicYearId":"%s","termNo":3,"name":"Clash","startDate":"2026-10-01","endDate":"2026-10-20"}
                """.formatted(yearId)).getBody()).contains("overlap");
        assertThat(api.post("/api/v1/admin/org/DISTRICT", sysadmin, """
                {"code":"GAS","name":"Duplicate","parentId":"%s"}
                """.formatted(KIGALI_CITY)).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void lookups_are_bounded_by_their_parent() throws Exception {
        assertThat(api.get("/api/v1/admin/org/SECTOR/lookup", sysadmin).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        // V3 reference data: Rwanda's 5 provinces, 30 districts and 416 sectors.
        assertThat(json(api.get("/api/v1/admin/org/PROVINCE/lookup", sysadmin).getBody())).hasSize(5);
        assertThat(json(api.get("/api/v1/admin/org/DISTRICT/lookup", sysadmin).getBody())).hasSize(30);
        assertThat(json(api.get("/api/v1/admin/org/DISTRICT/lookup?parentId=" + KIGALI_CITY, sysadmin).getBody()))
                .hasSize(3);
        assertThat(json(api.get("/api/v1/admin/org/SECTOR/lookup?parentId=" + GASABO, sysadmin).getBody()))
                .hasSize(15);
        assertThat(json(api.get("/api/v1/admin/org/SECTOR?size=1", sysadmin).getBody()).get("totalElements")
                .asInt()).isEqualTo(416);
    }

    @Test
    void a_school_carries_its_full_address_and_provinces_are_read_only() throws Exception {
        final JsonNode school = json(api.get("/api/v1/admin/org/SCHOOL?provinceId=" + KIGALI_CITY + "&q=kacyiru",
                sysadmin).getBody()).get("content").get(0);
        assertThat(school.get("provinceName").asText()).isEqualTo("City of Kigali");
        assertThat(school.get("districtName").asText()).isEqualTo("Gasabo");
        assertThat(school.get("sectorName").asText()).isEqualTo("Kacyiru");

        assertThat(api.post("/api/v1/admin/org/PROVINCE", sysadmin, """
                {"code":"X","name":"Sixth Province"}
                """).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void the_at_risk_margin_setting_changes_the_forecast() throws Exception {
        assertThat(dashboardStatus(1)).isEqualTo("AT_RISK");
        assertThat(api.put("/api/v1/admin/settings/progress.at-risk-margin", sysadmin, "{\"value\":\"0\"}")
                .getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(dashboardStatus(1)).isEqualTo("ON_TRACK");

        assertThat(api.put("/api/v1/admin/settings/progress.at-risk-margin", sysadmin, "{\"value\":\"0.9\"}")
                .getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(api.put("/api/v1/admin/settings/progress.pace-window-weeks", sysadmin, "{\"value\":\"2.5\"}")
                .getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(api.put("/api/v1/admin/settings/no.such.key", sysadmin, "{\"value\":\"1\"}")
                .getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void status_and_operations() throws Exception {
        final JsonNode status = json(api.get("/api/v1/admin/system/status", sysadmin).getBody());
        assertThat(status.get("databaseUp").asBoolean()).isTrue();
        assertThat(status.get("activeUsers").asInt()).isEqualTo(7);
        assertThat(status.get("activeSchools").asInt()).isEqualTo(2);

        assertThat(api.post("/api/v1/admin/system/caches/clear", sysadmin, null).getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(json(api.post("/api/v1/admin/system/sessions/revoke-all", sysadmin, null).getBody())
                .get("revoked").asInt()).isEqualTo(6);
        assertThat(api.get("/api/v1/auth/me", teacher).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(api.get("/api/v1/auth/me", sysadmin).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    private JsonNode mathSummary() throws Exception {
        return json(api.get("/api/v1/teacher/assignments/" + MATH_P5 + "/syllabus", teacher).getBody()).get("summary");
    }

    private String dashboardStatus(final int row) throws Exception {
        return json(api.get("/api/v1/teacher/dashboard", teacher).getBody()).get("assignments").get(row)
                .get("forecast").get("status").asText();
    }

    private JsonNode json(final String body) throws Exception {
        return objectMapper.readTree(body);
    }
}
