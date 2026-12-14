package rw.cimis.school;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

/**
 * The header's year switch: years are PLANNED, CURRENT or CLOSED; requests follow the selected
 * year; "Copy from last year" brings classes and the staff roster into a newly opened year.
 */
class AcademicYearScopeIT extends AbstractIntegrationTest {

    private static final String KACYIRU = "30000000-0000-0000-0000-000000000001";
    private static final String YEAR_2026 = "50000000-0000-0000-0000-000000000001";
    private static final String UWIMANA = "40000000-0000-0000-0000-000000000006";

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    private ApiClient api;
    private String admin;
    private String ht;

    @BeforeEach
    void setUp() {
        api = new ApiClient(rest);
        admin = api.login("sysadmin");
        ht = api.login("ht.kacyiru");
    }

    @Test
    void a_planned_year_cannot_be_selected_until_it_is_opened() throws Exception {
        final String next = createNextYear();
        assertThat(json(api.get("/api/v1/academic-years", ht))).hasSize(1);
        assertThat(api.inYear(HttpMethod.GET, "/api/v1/school/classes", ht, next, null).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(api.post("/api/v1/admin/academic/years/" + next + "/open", api.login("uwimana.marie"), null)
                .getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        final ResponseEntity<String> opened = api.post("/api/v1/admin/academic/years/" + next + "/open", admin, null);
        assertThat(opened.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(json(opened).get("status").asText()).isEqualTo("CURRENT");

        final JsonNode years = json(api.get("/api/v1/academic-years", ht));
        assertThat(years).hasSize(2);
        assertThat(years.get(0).get("id").asText()).isEqualTo(next);
        assertThat(years.get(1).get("status").asText()).isEqualTo("CLOSED");
        // The current year cannot be retired while it is open.
        assertThat(api.post("/api/v1/admin/academic/years/" + next + "/deactivate", admin, null).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void copying_classes_brings_last_years_classes_once() throws Exception {
        final int lastYear = classCount(YEAR_2026);
        assertThat(lastYear).isPositive();
        open(createNextYear());

        assertThat(json(api.get("/api/v1/school/classes", ht))).isEmpty();
        final JsonNode first = json(api.post("/api/v1/school/classes/copy-from-last-year", ht, null));
        assertThat(first.get("copied").asInt()).isEqualTo(lastYear);
        assertThat(first.get("fromYear").asText()).isEqualTo("2026/2027");
        assertThat(json(api.get("/api/v1/school/classes", ht))).hasSize(lastYear);

        final JsonNode again = json(api.post("/api/v1/school/classes/copy-from-last-year", ht, null));
        assertThat(again.get("copied").asInt()).isZero();
        assertThat(again.get("skipped").asInt()).isEqualTo(lastYear);

        // The closed year still answers, unchanged, when selected.
        assertThat(json(api.inYear(HttpMethod.GET, "/api/v1/school/classes", ht, YEAR_2026, null)))
                .hasSize(lastYear);
    }

    @Test
    void the_staff_roster_is_per_year_and_copies_forward() throws Exception {
        open(createNextYear());
        assertThat(json(api.get("/api/v1/school/teachers", ht)).get("content")).isEmpty();

        final JsonNode copied = json(api.post("/api/v1/school/teachers/copy-from-last-year", ht, null));
        assertThat(copied.get("copied").asInt()).isPositive();
        assertThat(staffIds(api.get("/api/v1/school/teachers", ht))).contains(UWIMANA);

        assertThat(api.post("/api/v1/school/teachers/" + UWIMANA + "/leave-year", ht, null).getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(staffIds(api.get("/api/v1/school/teachers", ht))).doesNotContain(UWIMANA);
        // Leaving one year leaves the others alone; and she still teaches classes in 2026/2027.
        assertThat(staffIds(api.inYear(HttpMethod.GET, "/api/v1/school/teachers", ht, YEAR_2026, null)))
                .contains(UWIMANA);
        assertThat(api.inYear(HttpMethod.POST, "/api/v1/school/teachers/" + UWIMANA + "/leave-year", ht, YEAR_2026,
                null).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void copying_needs_an_earlier_year() {
        final ResponseEntity<String> none = api.post("/api/v1/school/classes/copy-from-last-year", ht, null);
        assertThat(none.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(none.getBody()).contains("no earlier academic year");
    }

    private String createNextYear() throws Exception {
        final ResponseEntity<String> created = api.post("/api/v1/admin/academic/years", admin,
                "{\"name\":\"2027/2028\",\"startDate\":\"2027-09-06\",\"endDate\":\"2028-07-07\"}");
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(json(created).get("status").asText()).isEqualTo("PLANNED");
        return json(created).get("id").asText();
    }

    private void open(final String yearId) {
        assertThat(api.post("/api/v1/admin/academic/years/" + yearId + "/open", admin, null).getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    private int classCount(final String yearId) {
        return Objects.requireNonNull(jdbc.queryForObject("SELECT count(*) FROM class_group WHERE school_id = ?::uuid "
                + "AND academic_year_id = ?::uuid AND state = 'ACTIVE'", Integer.class, KACYIRU, yearId));
    }

    private List<String> staffIds(final ResponseEntity<String> page) throws Exception {
        final List<String> ids = new ArrayList<>();
        json(page).get("content").forEach(s -> ids.add(s.get("id").asText()));
        return ids;
    }

    private JsonNode json(final ResponseEntity<String> response) throws Exception {
        assertThat(response.getStatusCode().is2xxSuccessful()).as(response.getBody()).isTrue();
        return objectMapper.readTree(response.getBody());
    }
}
