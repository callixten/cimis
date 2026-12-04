package rw.cimis.security.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import rw.cimis.security.domain.EOrgLevel;

/** @param orgId the district, sector or school; omitted for the national level */
public record ViewAsRequest(
        @NotNull(message = "Choose a level") EOrgLevel level,
        UUID orgId) {
}
