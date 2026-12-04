package rw.cimis.admin.dto;

import java.time.Instant;
import java.time.LocalDate;

/** Health and headline counts for the admin overview. Counted on read, never stored. */
public record SystemStatusDto(
        boolean databaseUp,
        String databaseVersion,
        String schemaVersion,
        LocalDate businessDate,
        Instant serverTime,
        long activeUsers,
        long lockedUsers,
        long usersAwaitingPasswordChange,
        long activeDistricts,
        long activeSectors,
        long activeSchools,
        long recordsAwaitingValidation,
        long recordsValidated,
        long recordsRejected,
        long auditRecordsToday) {
}
