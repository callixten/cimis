package rw.cimis.admin;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import rw.cimis.AbstractIntegrationTest;
import rw.cimis.ApiClient;

/** Subject content: several lessons (topics) added to a unit at once. */
class AdminSubjectContentIT extends AbstractIntegrationTest {

    /** P5 Mathematics, unit 1 "Whole numbers": two seeded lessons. */
    private static final String UNIT = "82000000-0000-0000-0001-000000000001";
    private static final String BULK = "/api/v1/admin/curriculum/units/" + UNIT + "/topics/bulk";

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    private ApiClient api;
    private String national;

    @BeforeEach
    void setUp() {
        api = new ApiClient(rest);
        national = api.login("national");
    }

    @Test
    void several_lessons_are_numbered_after_the_last_one() throws Exception {
        final ResponseEntity<String> created = api.post(BULK, national, """
                {"plannedTermNo":2,"lessons":[
                  {"title":"Rounding numbers","plannedPeriods":3},
                  {"title":" Estimation ","plannedPeriods":2},
                  {"title":"Number patterns","plannedPeriods":1}]}
                """);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        final JsonNode lessons = objectMapper.readTree(created.getBody());
        assertThat(lessons).hasSize(3);
        assertThat(lessons.get(0).get("topicNo").asInt()).isEqualTo(3);
        assertThat(lessons.get(2).get("topicNo").asInt()).isEqualTo(5);
        assertThat(lessons.get(1).get("title").asText()).isEqualTo("Estimation");
        assertThat(lessons.get(0).get("plannedTermNo").asInt()).isEqualTo(2);
        assertThat(topics()).isEqualTo(5);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_record WHERE action = 'TOPICS_CREATED'",
                Integer.class)).isEqualTo(1);
    }

    @Test
    void a_bad_line_saves_nothing_and_teachers_are_refused() {
        final ResponseEntity<String> bad = api.post(BULK, national, """
                {"plannedTermNo":1,"lessons":[
                  {"title":"Fine","plannedPeriods":2},
                  {"title":"","plannedPeriods":2}]}
                """);
        assertThat(bad.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(topics()).isEqualTo(2);

        assertThat(api.post(BULK, api.login("uwimana.marie"),
                "{\"plannedTermNo\":1,\"lessons\":[{\"title\":\"X\",\"plannedPeriods\":1}]}").getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    private int topics() {
        return Objects.requireNonNull(
                jdbc.queryForObject("SELECT count(*) FROM topic WHERE unit_id = ?::uuid", Integer.class, UNIT));
    }
}
