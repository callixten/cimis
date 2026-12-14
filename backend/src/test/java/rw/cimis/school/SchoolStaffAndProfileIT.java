package rw.cimis.school;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import rw.cimis.AbstractIntegrationTest;
import rw.cimis.ApiClient;

/** A Head Teacher's school profile, logo and staff, and who may reach the school routes. */
class SchoolStaffAndProfileIT extends AbstractIntegrationTest {

    private static final String KACYIRU = "30000000-0000-0000-0000-000000000001";
    private static final String HT_KACYIRU_ID = "40000000-0000-0000-0000-000000000005";
    private static final String KACYIRU_SECTOR = "20000000-0000-0000-0000-000000000001";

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
    void the_head_teacher_keeps_the_profile_but_not_the_code_or_address() throws Exception {
        final ResponseEntity<String> saved = api.put("/api/v1/school/profile", ht, """
                {"name":"GS Kacyiru II","phone":"0788000000","email":"gs@kacyiru.rw","poBox":"PO 12",
                 "motto":"Learn to serve","ownership":"PUBLIC",
                 "levelIds":["b0000000-0000-0000-0000-000000000002","b0000000-0000-0000-0000-000000000003"]}
                """);
        assertThat(saved.getStatusCode()).isEqualTo(HttpStatus.OK);
        final JsonNode profile = json(saved);
        assertThat(profile.get("name").asText()).isEqualTo("GS Kacyiru II");
        assertThat(profile.get("code").asText()).isEqualTo("SCH-0001");
        assertThat(profile.get("districtName").asText()).isEqualTo("Gasabo");
        assertThat(profile.get("ownership").asText()).isEqualTo("PUBLIC");
        assertThat(profile.get("levels").toString()).isEqualTo("[\"Primary\",\"O-Level\"]");
        assertThat(profile.get("leaders").get(0).get("fullName").asText()).isNotBlank();
        assertThat(audit("SCHOOL_PROFILE_UPDATED")).isEqualTo(1);
    }

    @Test
    void a_logo_must_be_a_small_png_or_jpeg() {
        assertThat(upload("logo.gif", MediaType.IMAGE_GIF, new byte[] { 1, 2, 3 }).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(upload("big.png", MediaType.IMAGE_PNG, new byte[600 * 1024]).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(upload("logo.png", MediaType.IMAGE_PNG, new byte[] { (byte) 0x89, 'P', 'N', 'G' })
                .getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        final ResponseEntity<String> logo = api.get("/api/v1/school/profile/logo", ht);
        assertThat(logo.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(logo.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_PNG);
    }

    @Test
    void a_new_teacher_signs_in_and_must_choose_a_password_first() {
        final ResponseEntity<String> created = api.post("/api/v1/school/teachers", ht, """
                {"username":"new.kacyiru","temporaryPassword":"%s","fullName":"NEW Teacher","position":"TEACHER"}
                """.formatted(ApiClient.PASSWORD));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(jdbc.queryForObject("SELECT CAST(school_id AS text) FROM app_user WHERE username = 'new.kacyiru'",
                String.class)).isEqualTo(KACYIRU);

        final ResponseEntity<String> blocked = api.get("/api/v1/teacher/dashboard", api.login("new.kacyiru"));
        assertThat(blocked.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(audit("STAFF_CREATED")).isEqualTo(1);
    }

    @Test
    void a_dos_validates_lessons_like_the_head_teacher() {
        assertThat(api.post("/api/v1/school/teachers", ht, """
                {"username":"dos.kacyiru","temporaryPassword":"%s","fullName":"THE Dos","position":"DOS"}
                """.formatted(ApiClient.PASSWORD)).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        jdbc.update("UPDATE app_user SET must_change_password = false WHERE username = 'dos.kacyiru'");
        assertThat(api.get("/api/v1/teaching-records/pending", api.login("dos.kacyiru")).getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    void a_head_teacher_cannot_create_another_head_or_change_themselves() {
        assertThat(api.post("/api/v1/school/teachers", ht, """
                {"username":"ht.two","temporaryPassword":"%s","fullName":"X","position":"HEAD_TEACHER"}
                """.formatted(ApiClient.PASSWORD)).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(api.post("/api/v1/school/teachers/" + HT_KACYIRU_ID + "/deactivate", ht, null).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void only_a_head_teacher_reaches_the_school_routes() {
        assertThat(api.get("/api/v1/school/profile", api.login("uwimana.marie")).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(api.get("/api/v1/school/profile", api.login("gasabo.deo")).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        // A System Administrator viewing as the school acts as its Head Teacher.
        final ResponseEntity<String> viewing = api.call(HttpMethod.GET, "/api/v1/school/profile",
                api.login("sysadmin"), "SCHOOL." + KACYIRU, null);
        assertThat(viewing.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(viewing.getBody()).contains("SCH-0001");
    }

    @Test
    void the_national_administrator_creates_schools_but_not_accounts() {
        final String national = api.login("national");
        assertThat(api.post("/api/v1/admin/org/SCHOOL", national, """
                {"code":"SCH-0900","name":"GS New","parentId":"%s"}
                """.formatted(KACYIRU_SECTOR)).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(api.get("/api/v1/admin/curriculum/versions", national).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(api.get("/api/v1/admin/users", national).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private ResponseEntity<String> upload(final String name, final MediaType type, final byte[] bytes) {
        final HttpHeaders part = new HttpHeaders();
        part.setContentType(type);
        final LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new HttpEntity<>(new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return name;
            }
        }, part));
        final HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(ht);
        return rest.exchange("/api/v1/school/profile/logo", HttpMethod.PUT, new HttpEntity<>(body, headers),
                String.class);
    }

    private JsonNode json(final ResponseEntity<String> response) throws Exception {
        return objectMapper.readTree(response.getBody());
    }

    private int audit(final String action) {
        return Objects.requireNonNull(
                jdbc.queryForObject("SELECT count(*) FROM audit_record WHERE action = ?", Integer.class, action));
    }
}
