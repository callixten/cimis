package rw.cimis;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.LocalDate;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;

/**
 * Base for tests that need the real schema: local PostgreSQL ({@code cimis_test}), never H2 - the
 * progress queries use {@code FILTER (WHERE ...)} aggregates and the schema partial indexes.
 *
 * <p>Flyway cleans and rebuilds before each test, so every test starts from the demo seed. The
 * business clock is frozen at {@link #SEED_TODAY} and {@link #clockIsFrozen()} checks it.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    static {
        // Tests never call CimisApplication.main, so load .env (the datasource password) here.
        CimisApplication.loadDotenv();
        TestDatabase.createIfMissing();
    }

    /** The day the demo seed's figures are computed for (Wed, week 12 of Term 1). */
    protected static final LocalDate SEED_TODAY = LocalDate.of(2026, 12, 2);

    @Autowired
    private Flyway flyway;

    @Autowired
    private Clock businessClock;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void resetToSeed() {
        flyway.clean();
        flyway.migrate();
        // Cached token checks mirror rows the reseed just replaced.
        cacheManager.getCacheNames().forEach(name -> {
            final Cache cache = cacheManager.getCache(name);
            if (cache != null) {
                cache.clear();
            }
        });
    }

    @BeforeEach
    void clockIsFrozen() {
        assertThat(LocalDate.now(businessClock)).isEqualTo(SEED_TODAY);
    }
}
