package rw.cimis.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import rw.cimis.AbstractIntegrationTest;
import rw.cimis.ApiClient;

/** Accounts and role assignment by a System Administrator. */
class AdminUserIT extends AbstractIntegrationTest {

    private static final String SYSADMIN_ID = "40000000-0000-0000-0000-000000000001";
    private static final String HT_NYAMIRAMBO_ID = "40000000-0000-0000-0000-000000000007";
    private static final String GASABO = "10000000-0000-0000-0000-000000000001";
    private static final String NYAMIRAMBO = "30000000-0000-0000-0000-000000000002";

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
    void only_a_system_administrator_reaches_the_admin_routes() {
        for (final String user : new String[] { "national", "gasabo.deo", "ht.kacyiru", "uwimana.marie" }) {
            assertThat(api.get("/api/v1/admin/users", api.login(user)).getStatusCode())
                    .as(user).isEqualTo(HttpStatus.FORBIDDEN);
        }
        assertThat(api.get("/api/v1/admin/users", sysadmin).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void a_new_account_must_choose_its_own_password_first() {
        final ResponseEntity<String> created = api.post("/api/v1/admin/users", sysadmin, """
                {"username":"new.teacher","fullName":"NEW Teacher","role":"TEACHER",
                 "schoolId":"%s","temporaryPassword":"%s"}
                """.formatted(NYAMIRAMBO, ApiClient.PASSWORD));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        final String token = api.login("new.teacher");
        final ResponseEntity<String> blocked = api.get("/api/v1/teacher/dashboard", token);
        assertThat(blocked.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(blocked.getBody()).contains("Choose your own password");
        assertThat(audit("USER_CREATED")).isEqualTo(1);
    }

    @Test
    void the_role_decides_which_scope_is_required() {
        assertThat(api.post("/api/v1/admin/users", sysadmin, """
                {"username":"no.district","fullName":"X","role":"DISTRICT_ADMIN","temporaryPassword":"Temp@2026x"}
                """).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        // A school given to a district administrator is dropped; the district is kept.
        final ResponseEntity<String> ok = api.post("/api/v1/admin/users", sysadmin, """
                {"username":"deo.two","fullName":"X","role":"DISTRICT_ADMIN","districtId":"%s",
                 "schoolId":"%s","temporaryPassword":"Temp@2026x"}
                """.formatted(GASABO, NYAMIRAMBO));
        assertThat(ok.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(ok.getBody()).contains("\"schoolId\":null");
    }

    @Test
    void the_database_refuses_a_role_without_its_scope() {
        assertThatThrownBy(() -> jdbc.update("UPDATE app_user SET role = 'DISTRICT_ADMIN' WHERE username = ?",
                "ht.kacyiru")).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void a_role_change_ends_the_users_sessions() throws Exception {
        final String old = api.login("ht.nyamirambo");
        assertThat(api.get("/api/v1/auth/me", old).getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(api.put("/api/v1/admin/users/" + HT_NYAMIRAMBO_ID, sysadmin, """
                {"fullName":"MUGISHA Patrick","role":"TEACHER","schoolId":"%s"}
                """.formatted(NYAMIRAMBO)).getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(api.get("/api/v1/auth/me", old).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(json(api.get("/api/v1/auth/me", api.login("ht.nyamirambo")).getBody()).get("role").asText())
                .isEqualTo("TEACHER");
    }

    @Test
    void an_administrator_cannot_lock_themselves_out() {
        assertThat(api.post("/api/v1/admin/users/" + SYSADMIN_ID + "/deactivate", sysadmin, null).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(api.put("/api/v1/admin/users/" + SYSADMIN_ID, sysadmin, """
                {"fullName":"System Administrator","role":"NATIONAL_ADMIN"}
                """).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void deactivation_ends_sessions_and_activation_restores_sign_in() {
        final String old = api.login("ht.nyamirambo");
        assertThat(api.post("/api/v1/admin/users/" + HT_NYAMIRAMBO_ID + "/deactivate", sysadmin, null)
                .getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(api.get("/api/v1/auth/me", old).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(api.post("/api/v1/admin/users/" + HT_NYAMIRAMBO_ID + "/activate", sysadmin, null)
                .getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(api.login("ht.nyamirambo")).isNotBlank();
    }

    @Test
    void a_district_filter_finds_users_scoped_through_their_sector_or_school() throws Exception {
        final JsonNode page = json(api.get("/api/v1/admin/users?districtId=" + GASABO, sysadmin).getBody());
        assertThat(page.get("totalElements").asInt()).isEqualTo(4);
        assertThat(page.get("content").findValuesAsText("username"))
                .containsExactlyInAnyOrder("gasabo.deo", "kacyiru.seo", "ht.kacyiru", "uwimana.marie");
    }

    @Test
    void roles_list_counts_active_accounts() throws Exception {
        final JsonNode roles = json(api.get("/api/v1/admin/roles", sysadmin).getBody());
        assertThat(roles).hasSize(6);
        assertThat(roles.findValuesAsText("role")).contains("SYSTEM_ADMIN", "TEACHER");
        assertThat(roles.get(4).get("activeUsers").asInt()).isEqualTo(2);
    }

    @Test
    void an_administrator_chooses_whether_a_reset_password_must_change() throws Exception {
        final ResponseEntity<String> kept = api.post("/api/v1/admin/users/" + HT_NYAMIRAMBO_ID + "/reset-password",
                sysadmin, "{\"temporaryPassword\":\"Kigali#2027\",\"mustChange\":false}");
        assertThat(kept.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(json(kept.getBody()).get("mustChangePassword").asBoolean()).isFalse();
        assertThat(signIn("ht.nyamirambo", "Kigali#2027")).isEqualTo(HttpStatus.OK);

        // Without the choice, the owner must replace it (the default, as before).
        final ResponseEntity<String> forced = api.post("/api/v1/admin/users/" + HT_NYAMIRAMBO_ID
                + "/reset-password", sysadmin, "{\"temporaryPassword\":\"Kigali#2028\"}");
        assertThat(json(forced.getBody()).get("mustChangePassword").asBoolean()).isTrue();
    }

    @Test
    void a_bulk_reset_gives_one_level_the_same_password() throws Exception {
        final ResponseEntity<String> result = api.post("/api/v1/admin/users/reset-password", sysadmin,
                "{\"role\":\"HEAD_TEACHER\",\"districtId\":\"%s\",\"temporaryPassword\":\"Shared#2027\"}"
                        .formatted(GASABO));
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        // Only Gasabo's head teachers: Kacyiru is in Gasabo, Nyamirambo is not.
        assertThat(json(result.getBody()).get("reset").asInt()).isEqualTo(1);
        assertThat(signIn("ht.kacyiru", "Shared#2027")).isEqualTo(HttpStatus.OK);
        assertThat(signIn("ht.nyamirambo", ApiClient.PASSWORD)).isEqualTo(HttpStatus.OK);
        // Other levels keep their passwords.
        assertThat(signIn("uwimana.marie", ApiClient.PASSWORD)).isEqualTo(HttpStatus.OK);
        assertThat(audit("USER_PASSWORDS_RESET")).isEqualTo(1);

        assertThat(api.post("/api/v1/admin/users/reset-password", sysadmin,
                "{\"role\":\"SYSTEM_ADMIN\",\"temporaryPassword\":\"Shared#2027\"}").getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(api.post("/api/v1/admin/users/reset-password", api.login("national"),
                "{\"role\":\"TEACHER\",\"temporaryPassword\":\"Shared#2027\"}").getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    private HttpStatus signIn(final String username, final String password) {
        return HttpStatus.valueOf(api.call(org.springframework.http.HttpMethod.POST, "/api/v1/auth/login", null,
                "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)).getStatusCode().value());
    }

    private int audit(final String action) {
        final Integer count = jdbc.queryForObject("SELECT count(*) FROM audit_record WHERE action = ?",
                Integer.class, action);
        return count == null ? 0 : count;
    }

    private JsonNode json(final String body) throws Exception {
        return objectMapper.readTree(body);
    }
}
