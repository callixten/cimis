package rw.cimis.admin.dto;

import java.time.OffsetDateTime;

/**
 * One editable setting.
 *
 * @param type INTEGER or DECIMAL
 * @param defaultValue the {@code app.progress.*} value used when no row is stored
 */
public record SettingDto(
        String key,
        String label,
        String description,
        String type,
        String value,
        String defaultValue,
        String min,
        String max,
        OffsetDateTime updatedAt) {
}
