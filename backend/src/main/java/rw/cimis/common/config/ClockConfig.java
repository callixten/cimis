package rw.cimis.common.config;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The single source of "today" for teaching dates.
 *
 * <p>Injected so a test can freeze it, and pinned to Africa/Kigali rather than the host's zone:
 * a host on UTC would otherwise date a lesson recorded at 00:30 Kigali on the previous day, and
 * week/term boundaries would shift with it.
 *
 * <p>For {@code date} columns only. The {@code timestamptz} audit columns are UTC.
 */
@Configuration
public class ClockConfig {

    /**
     * Wall clock, or a fixed instant when {@code app.business.fixed-instant} is set (test profile
     * only, so progress assertions keep their meaning as the calendar moves).
     */
    @Bean
    public Clock businessClock(
            @Value("${app.business.zone:Africa/Kigali}") final String zone,
            @Value("${app.business.fixed-instant:}") final String fixedInstant) {

        final ZoneId zoneId = ZoneId.of(zone);
        return fixedInstant.isBlank()
                ? Clock.system(zoneId)
                : Clock.fixed(Instant.parse(fixedInstant), zoneId);
    }
}
