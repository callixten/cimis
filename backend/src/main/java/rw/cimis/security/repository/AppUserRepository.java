package rw.cimis.security.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.cimis.common.domain.EEntityState;
import rw.cimis.security.domain.AppUser;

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
}
