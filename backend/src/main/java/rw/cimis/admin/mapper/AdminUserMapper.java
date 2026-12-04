package rw.cimis.admin.mapper;

import java.time.Instant;

import rw.cimis.admin.dto.AdminUserDto;
import rw.cimis.security.domain.EUserRole;
import rw.cimis.security.repository.AppUserRepository.UserView;

public final class AdminUserMapper {

    private AdminUserMapper() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    public static AdminUserDto toDto(final UserView view) {
        final EUserRole role = EUserRole.valueOf(view.getRole());
        return new AdminUserDto(view.getId(), view.getUsername(), view.getFullName(), view.getEmail(),
                view.getPhone(), role, role.getDescription(), "ACTIVE".equals(view.getState()),
                Boolean.TRUE.equals(view.getMustChangePassword()),
                view.getLockedUntil() != null && view.getLockedUntil().isAfter(Instant.now()),
                view.getLastLoginAt(), view.getDistrictId(), view.getDistrictName(), view.getSectorId(),
                view.getSectorName(), view.getSchoolId(), view.getSchoolName());
    }
}
