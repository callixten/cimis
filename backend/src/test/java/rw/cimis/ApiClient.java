package rw.cimis;

import java.util.List;

import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** Small HTTP helper for integration tests: sign in as a seeded user, call with their token. */
public final class ApiClient {

    public static final String PASSWORD = "Cimis@2026";

    private final TestRestTemplate rest;

    public ApiClient(final TestRestTemplate rest) {
        this.rest = rest;
    }

    /** Signs in and returns the session token from the Set-Cookie header. */
    public String login(final String username) {
        final ResponseEntity<String> response = call(HttpMethod.POST, "/api/v1/auth/login", null,
                "{\"username\":\"" + username + "\",\"password\":\"" + PASSWORD + "\"}");
        final List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        if (cookies == null || cookies.isEmpty()) {
            throw new IllegalStateException("Login failed for " + username + ": " + response.getBody());
        }
        final String cookie = cookies.getFirst();
        return cookie.substring(cookie.indexOf('=') + 1, cookie.indexOf(';'));
    }

    public ResponseEntity<String> get(final String path, final String token) {
        return call(HttpMethod.GET, path, token, null);
    }

    public ResponseEntity<String> post(final String path, final String token, final String json) {
        return call(HttpMethod.POST, path, token, json);
    }

    public ResponseEntity<String> put(final String path, final String token, final String json) {
        return call(HttpMethod.PUT, path, token, json);
    }

    public ResponseEntity<String> call(final HttpMethod method, final String path, final String token,
            final String json) {
        return call(method, path, token, null, json);
    }

    /** @param viewAs the {@code cimis_view_as} cookie value, e.g. {@code SCHOOL.<uuid>}; null for none */
    public ResponseEntity<String> call(final HttpMethod method, final String path, final String token,
            final String viewAs, final String json) {
        final HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            headers.setBearerAuth(token);
        }
        if (viewAs != null) {
            headers.add(HttpHeaders.COOKIE, VIEW_AS_COOKIE + "=" + viewAs);
        }
        return rest.exchange(path, method, new HttpEntity<>(json, headers), String.class);
    }

    /** A call made in the academic year the header's year switch selected. */
    public ResponseEntity<String> inYear(final HttpMethod method, final String path, final String token,
            final String yearId, final String json) {
        final HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        headers.add(YEAR_HEADER, yearId);
        return rest.exchange(path, method, new HttpEntity<>(json, headers), String.class);
    }

    public static final String VIEW_AS_COOKIE = "cimis_view_as";
    public static final String YEAR_HEADER = "X-Academic-Year";
}
