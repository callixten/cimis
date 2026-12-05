package rw.cimis.school.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import rw.cimis.security.domain.EStaffPosition;

public record StaffDto(UUID id, String username, String fullName, String email, String phone,
        EStaffPosition position, String positionLabel, boolean active, boolean mustChangePassword,
        OffsetDateTime lastLoginAt) {
}
