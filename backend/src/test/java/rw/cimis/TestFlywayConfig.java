package rw.cimis;

import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * The test database is disposable: rebuild it at startup as well as before each test
 * ({@link AbstractIntegrationTest}). Otherwise an edited demo seed (V9xx) fails Flyway's checksum
 * validation before the first test can clean it.
 */
@Configuration
@Profile("test")
public class TestFlywayConfig {

    @Bean
    public FlywayMigrationStrategy cleanThenMigrate() {
        return flyway -> {
            flyway.clean();
            flyway.migrate();
        };
    }
}
