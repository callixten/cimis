package rw.cimis.progress;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import rw.cimis.AbstractIntegrationTest;
import rw.cimis.ApiClient;

/**
 * Workflow steps 4-7 against the demo seed: record, validate, progress, forecast. The expected
 * figures are the table at the top of V900__seed_demo.sql.
 */
class ProgressWorkflowIT extends AbstractIntegrationTest {

    private static final String MATH_P5 = "90000000-0000-0000-0000-000000000001";
    private static final String FRACTIONS = "83000000-0000-0000-0001-000000000003";
    private static final String SET_TOPIC = "83000000-0000-0000-0002-000000000001";

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    private ApiClient api;
    private String teacher;
    private String headTeacher;

    @BeforeEach
    void setUp() {
        api = new ApiClient(rest);
        teacher = api.login("uwimana.marie");
        headTeacher = api.login("ht.kacyiru");
    }

    @Test
    void dashboard_reflects_the_seed() throws Exception {
        final JsonNode d = json(api.get("/api/v1/teacher/dashboard", teacher).getBody());
        assertThat(d.get("totalWeeks").asInt()).isEqualTo(14);
        assertThat(d.get("currentWeek").asInt()).isEqualTo(12);
        assertThat(d.get("termElapsedPercent").asInt()).isEqualTo(83);
        assertThat(d.get("plannedPeriods").asInt()).isEqualTo(98 + 56 + 70);
        assertThat(d.get("completedPeriods").asInt()).isEqualTo(47 + 47 + 62);
        assertThat(d.get("overallStatus").asText()).isEqualTo("BEHIND");

        final JsonNode rows = d.get("assignments");
        assertThat(rows).hasSize(3);
        assertThat(rows.get(0).get("forecast").get("status").asText()).isEqualTo("BEHIND");
        assertThat(rows.get(0).get("forecast").get("weeksNeeded").asDouble()).isEqualTo(17.0);
        assertThat(rows.get(1).get("forecast").get("status").asText()).isEqualTo("AT_RISK");
        assertThat(rows.get(2).get("forecast").get("status").asText()).isEqualTo("ON_TRACK");
    }

    @Test
    void only_validated_records_count() throws Exception {
        final String id = json(api.post("/api/v1/teaching-records", teacher, lesson(MATH_P5, FRACTIONS, 4))
                .getBody()).get("id").asText();
        assertThat(mathCompleted()).isEqualTo(47);

        assertThat(api.post("/api/v1/teaching-records/" + id + "/validate", headTeacher, null).getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(mathCompleted()).isEqualTo(51);

        // A record is reviewed once.
        assertThat(api.post("/api/v1/teaching-records/" + id + "/validate", headTeacher, null).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void a_rejection_notifies_the_teacher_and_does_not_count() throws Exception {
        final String id = json(api.post("/api/v1/teaching-records", teacher, lesson(MATH_P5, FRACTIONS, 4))
                .getBody()).get("id").asText();
        final long before = json(api.get("/api/v1/notifications/unread-count", teacher).getBody()).get("count").asLong();

        assertThat(api.post("/api/v1/teaching-records/" + id + "/reject", headTeacher,
                "{\"reason\":\"Add the exercises given.\"}").getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(mathCompleted()).isEqualTo(47);
        assertThat(json(api.get("/api/v1/notifications/unread-count", teacher).getBody()).get("count").asLong())
                .isEqualTo(before + 1);
    }

    @Test
    void a_head_teacher_cannot_review_another_schools_records() throws Exception {
        final String id = json(api.post("/api/v1/teaching-records", teacher, lesson(MATH_P5, FRACTIONS, 4))
                .getBody()).get("id").asText();
        final String otherSchool = api.login("ht.nyamirambo");
        assertThat(api.post("/api/v1/teaching-records/" + id + "/validate", otherSchool, null).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(json(api.get("/api/v1/teaching-records/pending", otherSchool).getBody())
                .get("totalElements").asInt()).isZero();
    }

    @Test
    void a_topic_outside_the_assignments_syllabus_is_refused() {
        assertThat(api.post("/api/v1/teaching-records", teacher, lesson(MATH_P5, SET_TOPIC, 2)).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void the_database_refuses_self_review_and_half_reviewed_rows() {
        final String insert = """
                INSERT INTO teaching_record (id, assignment_id, topic_id, taught_on, periods, content_covered, status,
                    submitted_by_user_id, reviewed_at, reviewed_by_user_id)
                VALUES (gen_random_uuid(), ?::uuid, ?::uuid, DATE '2026-12-01', 2, 'x', ?, ?::uuid, %s, %s)
                """;
        final String teacherId = "40000000-0000-0000-0000-000000000006";
        // reviewer == submitter
        assertThatThrownBy(() -> jdbc.update(insert.formatted("now()", "?::uuid"), MATH_P5, FRACTIONS,
                "VALIDATED", teacherId, teacherId)).isInstanceOf(DataIntegrityViolationException.class);
        // validated without review stamps
        assertThatThrownBy(() -> jdbc.update(insert.formatted("NULL", "NULL"), MATH_P5, FRACTIONS,
                "VALIDATED", teacherId)).isInstanceOf(DataIntegrityViolationException.class);
    }

    private int mathCompleted() throws Exception {
        return json(api.get("/api/v1/teacher/assignments/" + MATH_P5 + "/syllabus", teacher).getBody())
                .get("summary").get("completedPeriods").asInt();
    }

    private static String lesson(final String assignment, final String topic, final int periods) {
        return """
                {"assignmentId":"%s","topicId":"%s","taughtOn":"2026-12-02","periods":%d,
                 "contentCovered":"Adding fractions with unlike denominators"}
                """.formatted(assignment, topic, periods);
    }

    private JsonNode json(final String body) throws Exception {
        return objectMapper.readTree(body);
    }
}
