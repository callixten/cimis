package rw.cimis.common.config;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAccessor;
import java.util.Optional;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;

import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.model.CurrentUserHolder;

/** Wires the two things JPA auditing needs: who acted, and when. */
@Configuration
public class AuditingConfig {

    /**
     * Feeds {@code created_by} / {@code updated_by} from the authenticated caller.
     *
     * <p>Returns empty outside a request - Flyway seeds and startup tasks have no actor, which
     * is exactly why those columns are nullable.
     */
    @Bean
    public AuditorAware<UUID> auditorAware() {
        return () -> Optional.ofNullable(CurrentUserHolder.get()).map(CurrentUserContext::userId);
    }

    /**
     * Supplies {@code created_at} / {@code updated_at} as an {@code OffsetDateTime}.
     *
     * <p>Required, not optional. Spring Data's default provider returns a
     * {@code LocalDateTime}, which it then cannot convert to the {@code OffsetDateTime} fields
     * on {@code BaseEntity}, and every insert fails at commit with "Cannot convert unsupported
     * date type java.time.LocalDateTime to java.time.OffsetDateTime".
     *
     * <p>UTC, so stored instants do not depend on the host's zone.
     * Business dates are a separate concern and come from an Africa/Kigali clock in the
     * services - these two columns record when a row was written, not when a lesson was taught.
     */
    @Bean
    public DateTimeProvider auditingDateTimeProvider() {
        return () -> Optional.of((TemporalAccessor) OffsetDateTime.now(ZoneOffset.UTC));
    }
}
