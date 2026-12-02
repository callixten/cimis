package rw.cimis.security.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.common.domain.EEntityState;
import rw.cimis.security.repository.AppUserRepository;

/**
 * Answers "is this token still valid for this user?" on every authenticated request.
 *
 * <p>Cached, because otherwise every request costs a database round trip just to read two
 * columns. The cache is short-lived and evicted explicitly whenever a user's tokens are
 * revoked, so a disabled account cannot keep working for the length of a TTL.
 */
@Service
@RequiredArgsConstructor
public class TokenValidationService {

    public static final String CACHE = "tokenChecks";

    private final AppUserRepository appUserRepository;

    /**
     * @param tokenVersion the version claim carried by the presented token
     * @return true only if the user is still active and the claim matches the stored version
     */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CACHE, key = "#userId.toString() + ':' + #tokenVersion")
    public boolean isTokenCurrent(final UUID userId, final int tokenVersion) {
        final Optional<AppUserRepository.TokenCheck> check = appUserRepository.findTokenCheckById(userId);
        return check
                .filter(row -> EEntityState.ACTIVE.equals(row.getState()))
                .filter(row -> row.getTokenVersion() != null && row.getTokenVersion() == tokenVersion)
                .isPresent();
    }

    /**
     * Whether this account still holds the password it was provisioned with.
     *
     * <p>Read from the database rather than carried as a token claim, so clearing the flag
     * takes effect on the next request instead of the next login. Cached under its own key in
     * the same cache, which the password-change path evicts wholesale.
     *
     * @return true when the caller must replace their password before doing anything else;
     *         true also for an unknown user, so a missing row cannot open the gate
     */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CACHE, key = "'pwd:' + #userId.toString()")
    public boolean mustChangePassword(final UUID userId) {
        return appUserRepository.findTokenCheckById(userId)
                .map(row -> !Boolean.FALSE.equals(row.getMustChangePassword()))
                .orElse(true);
    }

    /**
     * Drops every cached answer.
     *
     * <p>Called on password change, role change and deactivation. Clearing the whole cache
     * rather than one key is intentional: the key includes the token version, so the entry
     * that just became wrong is not the one being written - and at this scale the cache
     * refills in a handful of requests.
     */
    @CacheEvict(cacheNames = CACHE, allEntries = true)
    public void invalidateAll() {
        // Annotation-driven; nothing to do in the body.
    }
}
