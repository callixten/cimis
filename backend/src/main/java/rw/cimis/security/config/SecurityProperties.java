package rw.cimis.security.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

/** Everything under {@code app.security.*}. Values come from the environment, never hardcoded. */
@Component
@ConfigurationProperties(prefix = "app.security")
@Getter
@Setter
public class SecurityProperties {

    private Jwt jwt = new Jwt();
    private Cookie cookie = new Cookie();
    private Cors cors = new Cors();
    private Login login = new Login();

    @Getter
    @Setter
    public static class Jwt {
        /** Base64 or raw. Must decode to at least 32 bytes for HS256. */
        private String secret;

        private long expirationSeconds = 28800;

        /** Grace for clock drift - not a way to keep expired tokens alive. */
        private long clockSkewSeconds = 30;
    }

    @Getter
    @Setter
    public static class Cookie {
        private String name = "cimis_token";

        /** Which level a System Administrator is viewing as. Honoured for that role only. */
        private String viewAsName = "cimis_view_as";

        /** Must be true behind HTTPS; false only for plain-HTTP local development. */
        private boolean secure = false;
    }

    @Getter
    @Setter
    public static class Cors {
        /** Explicit origins. No wildcard is possible with a credentialed cookie. */
        private List<String> allowedOrigins = List.of("http://localhost:3200");
    }

    @Getter
    @Setter
    public static class Login {
        private int maxFailedAttempts = 5;
        private long lockoutSeconds = 900;
    }
}
