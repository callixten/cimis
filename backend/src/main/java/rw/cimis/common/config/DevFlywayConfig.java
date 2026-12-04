package rw.cimis.common.config;

import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Dev only: the demo seed (db/seed) and the dev login (db/dev) are edited as the reference data
 * grows, which changes their checksums. Without a repair, a dev database that applied an older
 * copy refuses to start ("Migration checksum mismatch") and nobody can sign in. Repair re-records
 * the checksums, then migrate applies whatever is new.
 *
 * Never active in production: there, db/migration files are immutable and a mismatch must stop
 * the start-up (CLAUDE.md section 2).
 */
@Configuration
@Profile("dev")
public class DevFlywayConfig {

    @Bean
    public FlywayMigrationStrategy repairThenMigrate() {
        return flyway -> {
            flyway.repair();
            flyway.migrate();
        };
    }
}
