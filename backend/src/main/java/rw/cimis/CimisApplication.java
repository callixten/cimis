package rw.cimis;

import java.io.File;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import io.github.cdimascio.dotenv.Dotenv;

/** CIMIS - Curriculum Implementation Management Information System. */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableJpaAuditing(auditorAwareRef = "auditorAware", dateTimeProviderRef = "auditingDateTimeProvider")
public class CimisApplication {

    public static void main(final String[] args) {
        loadDotenv();
        SpringApplication.run(CimisApplication.class, args);
    }

    /**
     * Loads .env into JVM system properties, whatever the working directory (./mvnw from
     * backend/ or an IDE rooted at the repo). A real environment variable always wins.
     */
    public static void loadDotenv() {
        final String envDir = new File(".env").exists() ? "."
                : new File("backend/.env").exists() ? "backend"
                        : ".";
        final Dotenv dotenv = Dotenv.configure().directory(envDir).ignoreIfMissing().load();
        dotenv.entries().forEach(entry -> {
            final String key = entry.getKey();
            if (System.getenv(key) == null && System.getProperty(key) == null) {
                System.setProperty(key, entry.getValue());
            }
        });
    }
}
