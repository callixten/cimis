package rw.cimis.school;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import rw.cimis.AbstractIntegrationTest;
import rw.cimis.ApiClient;

/** Education levels kept by administrators, and how grades, pathways and schools depend on them. */
class AdminLevelsIT extends AbstractIntegrationTest {

    private static final String KACYIRU = "30000000-0000-0000-0000-000000000001";
    private static final String YEAR = "50000000-0000-0000-0000-000000000001";
    private static final String S5 = "60000000-0000-0000-0000-000000000011";
    private static final String PRIMARY = "b0000000-0000-0000-0000-000000000002";
    private static final String A_LEVEL = "b0000000-0000-0000-0000-000000000004";
    private static final String MPC = "a2000000-0000-0000-0000-000000000001";
    private static final String LEVELS = "/api/v1/admin/academic/levels";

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
    void administrators_keep_the_levels() throws Exception {
        final ResponseEntity<String> created = api.post(LEVELS, national, level("adult", "Adult education", false));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(objectMapper.readTree(created.getBody()).get("code").asText()).isEqualTo("ADULT");
        assertThat(api.post(LEVELS, national, level("ADULT", "Again", false)).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        assertThat(api.get(LEVELS, api.login("uwimana.marie")).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(objectMapper.readTree(api.get(LEVELS, national).getBody())).hasSize(6);
    }

    @Test
    void a_grade_takes_only_its_levels_bands() throws Exception {
        // Primary is built in: S4-S6 is not one of its bands.
        final ResponseEntity<String> wrong = api.post("/api/v1/admin/academic/grades", national,
                grade("P7", PRIMARY, "S4_S6"));
        assertThat(wrong.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(wrong.getBody()).contains("not part of Primary");
        assertThat(api.post("/api/v1/admin/academic/grades", national, grade("P7", PRIMARY, "P4_P6")).getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
        // A level an administrator adds takes any band.
        final String adult = objectMapper.readTree(api.post(LEVELS, national, level("ADULT", "Adult", false))
                .getBody()).get("id").asText();
        assertThat(api.post("/api/v1/admin/academic/grades", national, grade("AD1", adult, "S1_S3")).getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void a_level_in_use_is_protected() {
        // Primary has grades.
        assertThat(api.post(LEVELS + "/" + PRIMARY + "/deactivate", national, null).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        // Pathways need a level whose classes follow a combination.
        assertThat(api.post("/api/v1/admin/academic/pathways", national,
                "{\"code\":\"PX\",\"name\":\"Primary X\",\"levelId\":\"%s\",\"sortOrder\":1}".formatted(PRIMARY))
                .getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        // Once a school has an A-Level class, A-Level keeps its combinations.
        final String ht = api.login("ht.kacyiru");
        jdbc.update("INSERT INTO school_level (school_id, level_id) VALUES (?::uuid, ?::uuid)", KACYIRU, A_LEVEL);
        api.put("/api/v1/school/combinations", ht, "{\"combinationIds\":[\"" + MPC + "\"]}");
        assertThat(api.post("/api/v1/school/classes", ht,
                "{\"academicYearId\":\"%s\",\"gradeId\":\"%s\",\"name\":\"S5 MPC\",\"combinationId\":\"%s\"}"
                        .formatted(YEAR, S5, MPC)).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        final ResponseEntity<String> change = api.put(LEVELS + "/" + A_LEVEL, national,
                level("A_LEVEL", "A-Level", false));
        assertThat(change.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(change.getBody()).contains("cannot change now");

        // And the school cannot drop A-Level while that class is active.
        final ResponseEntity<String> drop = api.put("/api/v1/school/profile", ht,
                "{\"name\":\"GS Kacyiru\",\"levelIds\":[]}");
        assertThat(drop.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(drop.getBody()).contains("A-Level");
    }

    private static String level(final String code, final String name, final boolean combinations) {
        return "{\"code\":\"%s\",\"name\":\"%s\",\"sortOrder\":9,\"hasCombinations\":%s}"
                .formatted(code, name, combinations);
    }

    private static String grade(final String code, final String levelId, final String band) {
        return "{\"code\":\"%s\",\"name\":\"Grade %s\",\"levelId\":\"%s\",\"levelBand\":\"%s\",\"sortOrder\":20}"
                .formatted(code, code, levelId, band);
    }
}
