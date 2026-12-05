package rw.cimis.security.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import rw.cimis.common.domain.BaseEntity;

/**
 * A login. The scope columns say which part of the country the user may see; which of them is
 * required follows from {@link EUserRole#getScopeLevel()} and is enforced by a CHECK.
 *
 * <p>Scope ids are plain UUID columns (with FKs in the migration) rather than associations, so
 * the security path never loads organisation rows to authenticate a request.
 */
@Entity
@Table(name = "app_user")
@Getter
@Setter
public class AppUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "username", nullable = false, length = 64)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 72)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 24)
    private EUserRole role;

    @Column(name = "district_id")
    private UUID districtId;

    @Column(name = "sector_id")
    private UUID sectorId;

    @Column(name = "school_id")
    private UUID schoolId;

    /** Head Teacher, DOS or Teacher; null for every role above the school. */
    @Enumerated(EnumType.STRING)
    @Column(name = "position", length = 24)
    private EStaffPosition position;

    /** Bumped to revoke every token this user holds. */
    @Column(name = "token_version", nullable = false)
    private Integer tokenVersion = 0;

    /** True while the account still holds a password an administrator set for it. */
    @Column(name = "must_change_password", nullable = false)
    private Boolean mustChangePassword = Boolean.TRUE;

    @Column(name = "failed_login_count", nullable = false)
    private Short failedLoginCount = 0;

    @Column(name = "locked_until")
    private OffsetDateTime lockedUntil;

    @Column(name = "last_login_at")
    private OffsetDateTime lastLoginAt;

    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(OffsetDateTime.now());
    }
}
