package rw.cimis.school;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import rw.cimis.AbstractIntegrationTest;
import rw.cimis.ApiClient;

/** Classes, students and course allocation inside one school. */
class SchoolRosterAndCoursesIT extends AbstractIntegrationTest {

    private static final String YEAR = "50000000-0000-0000-0000-000000000001";
    private static final String P5 = "60000000-0000-0000-0000-000000000005";
    private static final String P5_A = "70000000-0000-0000-0000-000000000001";
    private static final String P5_MATH = "81000000-0000-0000-0000-000000000001";
    private static final String P5_SET = "81000000-0000-0000-0000-000000000002";
    private static final String S1_MATH = "81000000-0000-0000-0000-000000000003";
    private static final String P5_A_MATH = "90000000-0000-0000-0000-000000000001";
    private static final String UWIMANA = "40000000-0000-0000-0000-000000000006";

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    private ApiClient api;
    private String ht;

    @BeforeEach
    void setUp() {
        api = new ApiClient(rest);
        ht = api.login("ht.kacyiru");
    }

    @Test
    void classes_are_unique_per_school_and_year() throws Exception {
        final String body = "{\"academicYearId\":\"%s\",\"gradeId\":\"%s\",\"name\":\"P5 B\"}".formatted(YEAR, P5);
        assertThat(api.post("/api/v1/school/classes", ht, body).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        final ResponseEntity<String> again = api.post("/api/v1/school/classes", ht, body);
        assertThat(again.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(again.getBody()).contains("already has a class with that name");
        // The same name is free in another school.
        assertThat(api.post("/api/v1/school/classes", api.login("ht.nyamirambo"), body).getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        final JsonNode classes = objectMapper.readTree(api.get("/api/v1/school/classes", ht).getBody());
        assertThat(classes).hasSize(3);
    }

    @Test
    void a_class_in_use_cannot_be_deactivated() {
        assertThat(api.post("/api/v1/school/classes/" + P5_A + "/deactivate", ht, null).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void students_have_codes_unique_per_school_and_one_class_per_year() throws Exception {
        final ResponseEntity<String> created = api.post("/api/v1/school/students", ht, student("ST-001", P5_A));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(objectMapper.readTree(created.getBody()).get("classGroupName").asText()).isEqualTo("P5 A");

        assertThat(api.post("/api/v1/school/students", ht, student("st-001", null)).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        assertThat(api.post("/api/v1/school/students", api.login("ht.nyamirambo"), student("ST-001", null))
                .getStatusCode()).isEqualTo(HttpStatus.CREATED);

        final JsonNode page = objectMapper.readTree(
                api.get("/api/v1/school/students?classGroupId=" + P5_A, ht).getBody());
        assertThat(page.get("totalElements").asInt()).isEqualTo(1);
    }

    @Test
    void another_schools_class_or_student_is_not_found() {
        final String nyamirambo = api.login("ht.nyamirambo");
        assertThat(api.post("/api/v1/school/students", nyamirambo, student("ST-9", P5_A)).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(api.put("/api/v1/school/classes/" + P5_A, nyamirambo,
                "{\"academicYearId\":\"%s\",\"gradeId\":\"%s\",\"name\":\"Mine\"}".formatted(YEAR, P5))
                .getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(api.call(HttpMethod.DELETE, "/api/v1/school/assignments/" + P5_A_MATH, nyamirambo, null)
                .getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void the_allocation_lists_every_course_of_the_class_grade() throws Exception {
        final JsonNode classes = objectMapper.readTree(api.get("/api/v1/school/assignments", ht).getBody());
        final JsonNode p5a = classes.get(0);
        assertThat(p5a.get("className").asText()).isEqualTo("P5 A");
        assertThat(p5a.get("courses")).hasSize(2);
        assertThat(p5a.get("courses").findValuesAsText("teacherId")).containsOnly(UWIMANA);
    }

    @Test
    void changing_the_teacher_is_a_handover_that_keeps_the_records() {
        assertThat(api.post("/api/v1/school/teachers", ht, """
                {"username":"second.teacher","temporaryPassword":"%s","fullName":"SECOND Teacher","position":"TEACHER"}
                """.formatted(ApiClient.PASSWORD)).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        final String second = jdbc.queryForObject(
                "SELECT CAST(id AS text) FROM app_user WHERE username = 'second.teacher'", String.class);
        final int records = Objects.requireNonNull(jdbc.queryForObject(
                "SELECT count(*) FROM teaching_record WHERE assignment_id = CAST(? AS uuid)", Integer.class, P5_A_MATH));

        assertThat(api.put("/api/v1/school/assignments", ht, assign(P5_MATH, second)).getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(jdbc.queryForObject("SELECT state FROM teaching_assignment WHERE id = CAST(? AS uuid)",
                String.class, P5_A_MATH)).isEqualTo("INACTIVE");
        assertThat(jdbc.queryForObject("""
                SELECT CAST(teacher_user_id AS text) FROM teaching_assignment
                WHERE class_group_id = CAST(? AS uuid) AND syllabus_id = CAST(? AS uuid) AND state = 'ACTIVE'
                """, String.class, P5_A, P5_MATH)).isEqualTo(second);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM teaching_record WHERE assignment_id = CAST(? AS uuid)",
                Integer.class, P5_A_MATH)).isEqualTo(records);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_record WHERE action = 'COURSE_HANDED_OVER'",
                Integer.class)).isEqualTo(1);
    }

    @Test
    void a_course_must_match_the_class_grade_and_the_teacher_the_school() {
        assertThat(api.put("/api/v1/school/assignments", ht, assign(S1_MATH, UWIMANA)).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        final String htNyamirambo = "40000000-0000-0000-0000-000000000007";
        assertThat(api.put("/api/v1/school/assignments", ht, assign(P5_SET, htNyamirambo)).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void the_summary_counts_the_school() throws Exception {
        final JsonNode summary = objectMapper.readTree(api.get("/api/v1/school/summary", ht).getBody());
        assertThat(summary.get("teachers").asInt()).isEqualTo(1);
        assertThat(summary.get("classes").asInt()).isEqualTo(2);
        assertThat(summary.get("unassignedCourses").asInt()).isZero();
    }

    private static String student(final String code, final String classGroupId) {
        return """
                {"studentCode":"%s","fullName":"MUGISHA Eric","sex":"M","dateOfBirth":"2015-03-01",
                 "academicYearId":"%s","classGroupId":%s}
                """.formatted(code, YEAR, classGroupId == null ? "null" : "\"" + classGroupId + "\"");
    }

    private static String assign(final String syllabusId, final String teacherId) {
        return "{\"classGroupId\":\"%s\",\"syllabusId\":\"%s\",\"teacherUserId\":\"%s\"}"
                .formatted(P5_A, syllabusId, teacherId);
    }
}
