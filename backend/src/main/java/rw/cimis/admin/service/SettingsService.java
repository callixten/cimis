package rw.cimis.admin.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.flywaydb.core.Flyway;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.academic.service.CalendarService;
import rw.cimis.admin.domain.SystemSetting;
import rw.cimis.admin.dto.RuntimeInfoDto;
import rw.cimis.admin.dto.SettingDto;
import rw.cimis.admin.dto.SettingsDto;
import rw.cimis.admin.repository.SystemSettingRepository;
import rw.cimis.audit.service.AuditService;
import rw.cimis.common.exception.BusinessRuleException;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.prediction.service.PredictionProperties;
import rw.cimis.security.config.SecurityProperties;
import rw.cimis.security.model.CurrentUserContext;

/**
 * The runtime settings a System Administrator may change, and the read-only facts shown beside
 * them.
 *
 * <p>Only the two forecast knobs are editable. {@code CompletionForecaster} stays pure: it still
 * receives the values as arguments from {@code PredictionService}, which reads them here. A
 * missing row falls back to {@code app.progress.*}.
 */
@Service
@RequiredArgsConstructor
public class SettingsService {

    public static final String PACE_WINDOW_WEEKS = "progress.pace-window-weeks";
    public static final String AT_RISK_MARGIN = "progress.at-risk-margin";

    /** What may be stored, and within which bounds. Matches the CHECK in V2__system_setting. */
    private static final List<Definition> DEFINITIONS = List.of(
            new Definition(PACE_WINDOW_WEEKS, "Pace window (teaching weeks)",
                    "Teaching pace is the average of validated periods per teaching week over this many "
                            + "recent teaching weeks.",
                    false, new BigDecimal("1"), new BigDecimal("12")),
            new Definition(AT_RISK_MARGIN, "At-risk margin",
                    "A class is At risk when its forecast uses more than (1 - margin) of the teaching weeks "
                            + "left. 0.15 keeps a 15% safety margin.",
                    true, new BigDecimal("0"), new BigDecimal("0.5")));

    private final SystemSettingRepository repository;
    private final SystemSettingCache cache;
    private final PredictionProperties defaults;
    private final SecurityProperties securityProperties;
    private final CalendarService calendarService;
    private final Flyway flyway;
    private final Environment environment;
    private final AuditService auditService;

    public int paceWindowWeeks() {
        final String value = cache.values().get(PACE_WINDOW_WEEKS);
        return value == null ? defaults.getPaceWindowWeeks() : Integer.parseInt(value);
    }

    public double atRiskMargin() {
        final String value = cache.values().get(AT_RISK_MARGIN);
        return value == null ? defaults.getAtRiskMargin() : Double.parseDouble(value);
    }

    @Transactional(readOnly = true)
    public SettingsDto all() {
        final Map<String, SystemSetting> rows = repository.findAll().stream()
                .collect(Collectors.toMap(SystemSetting::getKey, Function.identity()));
        final List<SettingDto> settings = DEFINITIONS.stream()
                .map(d -> toDto(d, rows.get(d.key())))
                .toList();
        return new SettingsDto(settings, runtime());
    }

    @Transactional
    public SettingDto update(final CurrentUserContext caller, final String key, final String rawValue) {
        final Definition definition = DEFINITIONS.stream().filter(d -> d.key().equals(key)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Setting", "key", key));
        final String value = definition.validate(rawValue);

        final SystemSetting row = repository.findById(key).orElseGet(() -> {
            final SystemSetting created = new SystemSetting();
            created.setKey(key);
            return created;
        });
        final String previous = row.getValue();
        row.setValue(value);
        row.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        row.setUpdatedBy(caller.userId());
        repository.saveAndFlush(row);
        cache.evict();

        auditService.record(caller.userId(), "SETTING_CHANGED", "system_setting", null,
                key + ": " + previous + " -> " + value);
        return toDto(definition, row);
    }

    private SettingDto toDto(final Definition definition, final SystemSetting row) {
        final String fallback = PACE_WINDOW_WEEKS.equals(definition.key())
                ? String.valueOf(defaults.getPaceWindowWeeks())
                : String.valueOf(defaults.getAtRiskMargin());
        return new SettingDto(definition.key(), definition.label(), definition.description(),
                definition.decimal() ? "DECIMAL" : "INTEGER",
                row == null ? fallback : row.getValue(), fallback,
                definition.min().toPlainString(), definition.max().toPlainString(),
                row == null ? null : row.getUpdatedAt());
    }

    private RuntimeInfoDto runtime() {
        final var current = flyway.info().current();
        return new RuntimeInfoDto(
                environment.getProperty("app.business.zone", "Africa/Kigali"),
                calendarService.today(),
                securityProperties.getJwt().getExpirationSeconds(),
                securityProperties.getLogin().getMaxFailedAttempts(),
                securityProperties.getLogin().getLockoutSeconds(),
                current == null ? null : current.getVersion().getVersion(),
                List.of(environment.getActiveProfiles()));
    }

    private record Definition(String key, String label, String description, boolean decimal,
            BigDecimal min, BigDecimal max) {

        /** @return the value normalised for storage */
        String validate(final String raw) {
            final String trimmed = raw == null ? "" : raw.trim();
            final BigDecimal number;
            try {
                number = new BigDecimal(trimmed);
            } catch (final NumberFormatException ex) {
                throw new BusinessRuleException(label + " must be a number.");
            }
            if (!decimal && number.stripTrailingZeros().scale() > 0) {
                throw new BusinessRuleException(label + " must be a whole number.");
            }
            if (number.compareTo(min) < 0 || number.compareTo(max) > 0) {
                throw new BusinessRuleException(label + " must be between " + min.toPlainString() + " and "
                        + max.toPlainString() + ".");
            }
            return decimal ? number.stripTrailingZeros().toPlainString() : String.valueOf(number.intValueExact());
        }
    }
}
