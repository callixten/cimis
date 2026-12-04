package rw.cimis.admin.dto;

import java.time.LocalDate;
import java.util.List;

/** Read-only facts about the running system, shown beside the settings. */
public record RuntimeInfoDto(
        String businessZone,
        LocalDate businessDate,
        long sessionLifetimeSeconds,
        int maxFailedLogins,
        long lockoutSeconds,
        String schemaVersion,
        List<String> activeProfiles) {
}
