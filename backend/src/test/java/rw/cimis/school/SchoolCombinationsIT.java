package rw.cimis.school;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;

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

/** Pathways and combinations: the national catalogue, a school's offer, classes and their courses. */
class SchoolCombinationsIT extends AbstractIntegrationTest {

    private static final String KACYIRU = "30000000-0000-0000-0000-000000000001";
    private static final String YEAR = "50000000-0000-0000-0000-000000000001";
    private static final String P5 = "60000000-0000-0000-0000-000000000005";
    private static final String S5 = "60000000-0000-0000-0000-000000000011";
    private static final String CBC = "80000000-0000-0000-0000-000000000001";
    private static final String MATH = "61000000-0000-0000-0000-000000000001";
    private static final String ENG = "61000000-0000-0000-0000-000000000003";
    private static final String BIO = "61000000-0000-0000-0000-000000000004";
    private static final String GEN = "a1000000-0000-0000-0000-000000000001";
    private static final String MPC = "a2000000-0000-0000-0000-000000000001";
    private static final String PCB = "a2000000-0000-0000-0000-000000000002";
    private static final String A_LEVEL = "b0000000-0000-0000-0000-000000000004";
    private static final String TVET = "b0000000-0000-0000-0000-000000000005";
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
        jdbc.update("INSERT INTO school_level (school_id, level_id) VALUES (?::uuid, ?::uuid)", KACYIRU, A_LEVEL);
    }

    @Test
    void administrators_own_the_catalogue() throws Exception {
        final String national = api.login("national");
        final ResponseEntity<String> created = api.post("/api/v1/admin/academic/combinations", national,
                "{\"pathwayId\":\"%s\",\"code\":\"mce\",\"name\":\"Mathematics, Computer, Economics\"}"
                        .formatted(GEN));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(objectMapper.readTree(created.getBody()).get("code").asText()).isEqualTo("MCE");
        assertThat(objectMapper.readTree(created.getBody()).get("levelName").asText()).isEqualTo("A-Level");

        assertThat(api.post("/api/v1/admin/academic/pathways", api.login("sysadmin"),
                "{\"code\":\"ART\",\"name\":\"Arts and Crafts\",\"levelId\":\"%s\",\"sortOrder\":4}"
                        .formatted(TVET))
                .getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(api.get("/api/v1/admin/academic/pathways", api.login("uwimana.marie")).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(api.get("/api/v1/school/combinations", api.login("uwimana.marie")).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void a_syllabus_combination_must_match_the_grade_level() {
        final String admin = api.login("sysadmin");
        // P5 is Primary: no combinations.
        final ResponseEntity<String> wrong = api.post("/api/v1/admin/curriculum/syllabi", admin,
                syllabus(P5, ENG, MPC));
        assertThat(wrong.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(wrong.getBody()).contains("no combinations");
        // The same subject may exist once per combination, and once as a common course.
        assertThat(api.post("/api/v1/admin/curriculum/syllabi", admin, syllabus(S5, MATH, MPC)).getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
        assertThat(api.post("/api/v1/admin/curriculum/syllabi", admin, syllabus(S5, MATH, PCB)).getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
        assertThat(api.post("/api/v1/admin/curriculum/syllabi", admin, syllabus(S5, MATH, null)).getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
        assertThat(api.post("/api/v1/admin/curriculum/syllabi", admin, syllabus(S5, MATH, MPC)).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void a_school_offers_combinations_and_classes_follow_one() throws Exception {
        final JsonNode offer = objectMapper.readTree(
                api.put("/api/v1/school/combinations", ht, ids(MPC)).getBody());
        assertThat(offered(offer)).containsExactly("MPC");
        // Another school sees the catalogue but not Kacyiru's offer.
        assertThat(offered(objectMapper.readTree(
                api.get("/api/v1/school/combinations", api.login("ht.nyamirambo")).getBody()))).isEmpty();

        assertThat(api.post("/api/v1/school/classes", ht, schoolClass(S5, "S5 X", null)).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(api.post("/api/v1/school/classes", ht, schoolClass(P5, "P5 X", MPC)).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        final ResponseEntity<String> notOffered = api.post("/api/v1/school/classes", ht,
                schoolClass(S5, "S5 PCB", PCB));
        assertThat(notOffered.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(notOffered.getBody()).contains("does not offer PCB");

        final ResponseEntity<String> created = api.post("/api/v1/school/classes", ht, schoolClass(S5, "S5 MPC", MPC));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        final JsonNode schoolClass = objectMapper.readTree(created.getBody());
        assertThat(schoolClass.get("combinationCode").asText()).isEqualTo("MPC");
        assertThat(schoolClass.get("levelName").asText()).isEqualTo("A-Level");

        final ResponseEntity<String> drop = api.put("/api/v1/school/combinations", ht, ids());
        assertThat(drop.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(drop.getBody()).contains("S5 MPC");
    }

    @Test
    void a_class_studies_its_grade_common_courses_and_its_combination() throws Exception {
        final String admin = api.login("sysadmin");
        final String eng = id(api.post("/api/v1/admin/curriculum/syllabi", admin, syllabus(S5, ENG, null)));
        final String math = id(api.post("/api/v1/admin/curriculum/syllabi", admin, syllabus(S5, MATH, MPC)));
        final String bio = id(api.post("/api/v1/admin/curriculum/syllabi", admin, syllabus(S5, BIO, PCB)));
        api.put("/api/v1/school/combinations", ht, ids(MPC, PCB));
        final String classId = id(api.post("/api/v1/school/classes", ht, schoolClass(S5, "S5 MPC", MPC)));

        final JsonNode allocation = objectMapper.readTree(api.get("/api/v1/school/assignments", ht).getBody());
        final JsonNode s5 = StreamSupport.stream(allocation.spliterator(), false)
                .filter(c -> c.get("classGroupId").asText().equals(classId))
                .findFirst().orElseThrow(() -> new AssertionError("class " + classId + " not in allocation"));
        assertThat(s5.get("combinationCode").asText()).isEqualTo("MPC");
        final List<String> syllabi = new ArrayList<>();
        s5.get("courses").forEach(c -> syllabi.add(c.get("syllabusId").asText()));
        assertThat(syllabi).containsExactlyInAnyOrder(eng, math).doesNotContain(bio);

        assertThat(api.put("/api/v1/school/assignments", ht, assign(classId, bio)).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(api.put("/api/v1/school/assignments", ht, assign(classId, math)).getStatusCode().is2xxSuccessful())
                .isTrue();
    }

    private String id(final ResponseEntity<String> response) throws Exception {
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return objectMapper.readTree(response.getBody()).get("id").asText();
    }

    private static List<String> offered(final JsonNode offer) {
        final List<String> codes = new ArrayList<>();
        offer.get("levels").forEach(l -> l.get("pathways").forEach(p -> p.get("combinations").forEach(c -> {
            if (c.get("offered").asBoolean()) {
                codes.add(c.get("code").asText());
            }
        })));
        return codes;
    }

    private static String ids(final String... ids) {
        return "{\"combinationIds\":[" + String.join(",", List.of(ids).stream().map(i -> "\"" + i + "\"").toList())
                + "]}";
    }

    private static String syllabus(final String grade, final String subject, final String combination) {
        return "{\"curriculumVersionId\":\"%s\",\"gradeId\":\"%s\",\"subjectId\":\"%s\",\"periodsPerWeek\":5,%s}"
                .formatted(CBC, grade, subject, json("combinationId", combination));
    }

    private static String schoolClass(final String grade, final String name, final String combination) {
        return "{\"academicYearId\":\"%s\",\"gradeId\":\"%s\",\"name\":\"%s\",%s}"
                .formatted(YEAR, grade, name, json("combinationId", combination));
    }

    private static String assign(final String classId, final String syllabusId) {
        return "{\"classGroupId\":\"%s\",\"syllabusId\":\"%s\",\"teacherUserId\":\"%s\"}"
                .formatted(classId, syllabusId, UWIMANA);
    }

    private static String json(final String key, final String value) {
        return "\"" + key + "\":" + (value == null ? "null" : "\"" + value + "\"");
    }
}
