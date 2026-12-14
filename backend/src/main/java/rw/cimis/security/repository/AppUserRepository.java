package rw.cimis.security.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.common.domain.EEntityState;
import rw.cimis.security.domain.AppUser;
import rw.cimis.security.domain.EUserRole;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    /** Case-insensitive, matching the uq_app_user_username functional index. */
    @Query("SELECT u FROM AppUser u WHERE LOWER(u.username) = LOWER(:username)")
    Optional<AppUser> findByUsernameIgnoreCase(@Param("username") String username);

    /**
     * The three fields the filter needs to decide whether a token is still good, without
     * loading the whole row or its password hash on every request.
     */
    @Query("""
            SELECT u.tokenVersion AS tokenVersion, u.state AS state,
                   u.mustChangePassword AS mustChangePassword
            FROM AppUser u WHERE u.id = :id
            """)
    Optional<TokenCheck> findTokenCheckById(@Param("id") UUID id);

    interface TokenCheck {
        Integer getTokenVersion();

        EEntityState getState();

        Boolean getMustChangePassword();
    }

    /**
     * The admin account list. A user's district and sector are derived through their school or
     * sector, so a district filter also finds that district's head teachers and teachers.
     *
     * <p>Filters are passed as text, '' meaning "any": a null UUID or enum parameter in a native
     * query has no type PostgreSQL can infer.
     */
    String USER_VIEW_FROM = """
            FROM app_user u
            LEFT JOIN school sc ON sc.id = u.school_id
            LEFT JOIN sector se ON se.id = COALESCE(sc.sector_id, u.sector_id)
            LEFT JOIN district d ON d.id = COALESCE(se.district_id, u.district_id)
            WHERE (:q = '' OR lower(u.username) LIKE :q OR lower(u.full_name) LIKE :q)
              AND (:role = '' OR u.role = :role)
              AND (:state = '' OR u.state = :state)
              AND (:districtId = '' OR CAST(d.id AS text) = :districtId)
              AND (:sectorId = '' OR CAST(se.id AS text) = :sectorId)
              AND (:schoolId = '' OR CAST(sc.id AS text) = :schoolId)
            """;

    String USER_VIEW_SELECT = """
            SELECT u.id AS id, u.username AS username, u.full_name AS fullName, u.email AS email,
                   u.phone AS phone, u.role AS role, u.state AS state,
                   u.must_change_password AS mustChangePassword, u.locked_until AS lockedUntil,
                   u.last_login_at AS lastLoginAt,
                   d.id AS districtId, d.name AS districtName, se.id AS sectorId, se.name AS sectorName,
                   sc.id AS schoolId, sc.name AS schoolName
            """;

    /** Ids of the accounts a bulk reset targets: the list filters, without text search. */
    @Query(value = "SELECT u.id " + USER_VIEW_FROM, nativeQuery = true)
    List<UUID> findIdsInScope(@Param("q") String q, @Param("role") String role, @Param("state") String state,
            @Param("districtId") String districtId, @Param("sectorId") String sectorId,
            @Param("schoolId") String schoolId);

    @Query(value = USER_VIEW_SELECT + USER_VIEW_FROM + " ORDER BY lower(u.full_name), u.id",
            countQuery = "SELECT count(*) " + USER_VIEW_FROM,
            nativeQuery = true)
    Page<UserView> search(@Param("q") String q, @Param("role") String role, @Param("state") String state,
            @Param("districtId") String districtId, @Param("sectorId") String sectorId,
            @Param("schoolId") String schoolId, Pageable pageable);

    @Query(value = USER_VIEW_SELECT + """
            FROM app_user u
            LEFT JOIN school sc ON sc.id = u.school_id
            LEFT JOIN sector se ON se.id = COALESCE(sc.sector_id, u.sector_id)
            LEFT JOIN district d ON d.id = COALESCE(se.district_id, u.district_id)
            WHERE u.id = :id
            """, nativeQuery = true)
    Optional<UserView> findUserView(@Param("id") UUID id);

    interface UserView {
        UUID getId();

        String getUsername();

        String getFullName();

        String getEmail();

        String getPhone();

        String getRole();

        String getState();

        Boolean getMustChangePassword();

        Instant getLockedUntil();

        Instant getLastLoginAt();

        UUID getDistrictId();

        String getDistrictName();

        UUID getSectorId();

        String getSectorName();

        UUID getSchoolId();

        String getSchoolName();
    }

    @Query("""
            SELECT u.role AS role, COUNT(u) AS users FROM AppUser u
            WHERE u.state = rw.cimis.common.domain.EEntityState.ACTIVE
            GROUP BY u.role
            """)
    List<RoleCount> countActiveByRole();

    interface RoleCount {
        EUserRole getRole();

        Long getUsers();
    }

    long countByStateAndSchoolId(EEntityState state, UUID schoolId);

    /**
     * A school's staff (Head Teacher, DOS, teachers) on one year's roster, filtered by text and
     * position.
     */
    @Query("""
            SELECT u FROM AppUser u
            WHERE u.schoolId = :schoolId
              AND u.position IN :positions
              AND (:q = '' OR LOWER(u.fullName) LIKE :q OR LOWER(u.username) LIKE :q)
              AND EXISTS (SELECT 1 FROM SchoolStaffYear r
                          WHERE r.userId = u.id AND r.schoolId = :schoolId AND r.academicYearId = :yearId
                            AND r.state = rw.cimis.common.domain.EEntityState.ACTIVE)
            ORDER BY LOWER(u.fullName), u.id
            """)
    Page<AppUser> findStaff(@Param("schoolId") UUID schoolId, @Param("yearId") UUID yearId,
            @Param("positions") java.util.Collection<rw.cimis.security.domain.EStaffPosition> positions,
            @Param("q") String q, Pageable pageable);

    /** Active staff on one school's roster for one year, for pickers. Bounded by one school's staff. */
    @Query("""
            SELECT u FROM AppUser u
            WHERE u.schoolId = :schoolId
              AND u.state = rw.cimis.common.domain.EEntityState.ACTIVE
              AND u.position IN :positions
              AND EXISTS (SELECT 1 FROM SchoolStaffYear r
                          WHERE r.userId = u.id AND r.schoolId = :schoolId AND r.academicYearId = :yearId
                            AND r.state = rw.cimis.common.domain.EEntityState.ACTIVE)
            ORDER BY u.fullName
            """)
    List<AppUser> findRoster(@Param("schoolId") UUID schoolId, @Param("yearId") UUID yearId,
            @Param("positions") java.util.Collection<rw.cimis.security.domain.EStaffPosition> positions);

    /** Active staff of a school for pickers and the profile. Bounded by one school's staff. */
    List<AppUser> findBySchoolIdAndStateAndPositionInOrderByFullNameAsc(UUID schoolId, EEntityState state,
            java.util.Collection<rw.cimis.security.domain.EStaffPosition> positions);

    /** Signs out every account but one by invalidating the token version they carry. */
    @Modifying
    @Query("UPDATE AppUser u SET u.tokenVersion = u.tokenVersion + 1 WHERE u.id <> :keep")
    int revokeAllExcept(@Param("keep") UUID keep);
}
