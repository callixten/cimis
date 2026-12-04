package rw.cimis.admin.service;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.flywaydb.core.Flyway;
import org.springframework.cache.CacheManager;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rw.cimis.admin.dto.AuditRecordDto;
import rw.cimis.admin.dto.SystemStatusDto;
import rw.cimis.audit.repository.AuditRecordRepository;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.util.PageRequestUtils;
import rw.cimis.security.model.CurrentUserContext;
import rw.cimis.security.repository.AppUserRepository;
import rw.cimis.security.service.TokenValidationService;

/** Health, cache and session operations, and the audit trail. */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminSystemService {

    private static final Instant BEGINNING = Instant.parse("2000-01-01T00:00:00Z");
    private static final Instant FAR_FUTURE = Instant.parse("2999-01-01T00:00:00Z");

    private final JdbcTemplate jdbc;
    private final Flyway flyway;
    private final Clock businessClock;
    private final CacheManager cacheManager;
    private final TokenValidationService tokenValidationService;
    private final AppUserRepository userRepository;
    private final AuditRecordRepository auditRecordRepository;
    private final AuditService auditService;

    /** Never throws for a database outage: the page must still say the database is down. */
    public SystemStatusDto status() {
        final LocalDate today = LocalDate.now(businessClock);
        final Instant now = Instant.now();
        final var current = flyway.info().current();
        final String schema = current == null ? null : current.getVersion().getVersion();
        try {
            final Timestamp startOfDay = Timestamp.from(today.atStartOfDay(businessClock.getZone()).toInstant());
            return new SystemStatusDto(true,
                    jdbc.queryForObject("SELECT current_setting('server_version')", String.class),
                    schema, today, now,
                    count("SELECT count(*) FROM app_user WHERE state = 'ACTIVE'"),
                    count("SELECT count(*) FROM app_user WHERE locked_until > ?", Timestamp.from(now)),
                    count("SELECT count(*) FROM app_user WHERE state = 'ACTIVE' AND must_change_password"),
                    count("SELECT count(*) FROM district WHERE state = 'ACTIVE'"),
                    count("SELECT count(*) FROM sector WHERE state = 'ACTIVE'"),
                    count("SELECT count(*) FROM school WHERE state = 'ACTIVE'"),
                    count("SELECT count(*) FROM teaching_record WHERE status = 'SUBMITTED'"),
                    count("SELECT count(*) FROM teaching_record WHERE status = 'VALIDATED'"),
                    count("SELECT count(*) FROM teaching_record WHERE status = 'REJECTED'"),
                    count("SELECT count(*) FROM audit_record WHERE occurred_at >= ?", startOfDay));
        } catch (final DataAccessException ex) {
            log.error("[System] - STATUS_DB_UNAVAILABLE", ex);
            return new SystemStatusDto(false, null, schema, today, now, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        }
    }

    /** Drops every in-process cache; the next requests refill them from the database. */
    @Transactional
    public void clearCaches(final CurrentUserContext caller) {
        cacheManager.getCacheNames().forEach(name -> {
            final var cache = cacheManager.getCache(name);
            if (cache != null) {
                cache.clear();
            }
        });
        auditService.record(caller.userId(), "CACHES_CLEARED", "system", null,
                String.join(", ", cacheManager.getCacheNames()));
    }

    /** Signs out every account except the caller's, e.g. after a suspected leak. */
    @Transactional
    public int revokeAllSessions(final CurrentUserContext caller) {
        final int revoked = userRepository.revokeAllExcept(caller.userId());
        tokenValidationService.invalidateAll();
        auditService.record(caller.userId(), "SESSIONS_REVOKED", "app_user", null, revoked + " account(s)");
        log.warn("[Security] - SESSIONS_REVOKED: by: {}, accounts: {}", caller.username(), revoked);
        return revoked;
    }

    /** Dates are Kigali days, inclusive. */
    @Transactional(readOnly = true)
    public PageResponseDto<AuditRecordDto> audit(final String actor, final String action, final String entityType,
            final LocalDate from, final LocalDate to, final int page, final int size) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new BusinessRuleException("The end date must not come before the start date.");
        }
        final ZoneId zone = businessClock.getZone();
        final Instant fromInstant = from == null ? BEGINNING : from.atStartOfDay(zone).toInstant();
        final Instant toInstant = to == null ? FAR_FUTURE : to.plusDays(1).atStartOfDay(zone).toInstant();
        return PageResponseDto.from(auditRecordRepository.search(like(actor),
                action == null || action.isBlank() ? "" : action.trim().toUpperCase() + "%",
                entityType == null ? "" : entityType.trim().toLowerCase(), fromInstant, toInstant,
                PageRequestUtils.unsortedClamped(page, size)),
                v -> new AuditRecordDto(v.getId(), v.getOccurredAt(), v.getActorUserId(), v.getActorUsername(),
                        v.getActorName(), v.getAction(), v.getEntityType(), v.getEntityId(), v.getDetail()));
    }

    private long count(final String sql, final Object... args) {
        final Long value = jdbc.queryForObject(sql, Long.class, args);
        return value == null ? 0 : value;
    }

    private static String like(final String value) {
        return value == null || value.isBlank() ? "" : "%" + value.trim().toLowerCase() + "%";
    }
}
