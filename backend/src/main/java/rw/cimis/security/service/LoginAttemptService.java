package rw.cimis.security.service;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rw.cimis.security.config.SecurityProperties;
import rw.cimis.security.domain.AppUser;
import rw.cimis.security.repository.AppUserRepository;

/**
 * Tracks failed logins and applies the lockout.
 *
 * <p>A separate bean purely so the counter survives the exception that follows it.
 *
 * <p>A failed login ends by throwing, and throwing a runtime exception rolls the transaction
 * back - taking the incremented counter with it. The lockout then never triggers, however many
 * attempts are made, and the throttle silently does nothing. Running the increment in its own
 * transaction is what makes it stick. It has to live in another bean for that: Spring's
 * transaction advice is applied by a proxy, so a method calling a
 * {@code REQUIRES_NEW} method on {@code this} would get no new transaction at all.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LoginAttemptService {

    private final AppUserRepository appUserRepository;
    private final SecurityProperties properties;

    /**
     * Records a failure and locks the account once the limit is reached.
     *
     * <p>Committed independently of the caller's transaction, which is about to roll back.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registerFailure(final UUID userId) {
        appUserRepository.findById(userId).ifPresent(user -> {
            final short attempts = (short) (user.getFailedLoginCount() + 1);

            if (attempts >= properties.getLogin().getMaxFailedAttempts()) {
                user.setLockedUntil(OffsetDateTime.now()
                        .plusSeconds(properties.getLogin().getLockoutSeconds()));
                user.setFailedLoginCount((short) 0);
                log.warn("[Security] - ACCOUNT_LOCKED: username: {}, until: {}",
                        user.getUsername(), user.getLockedUntil());
            } else {
                user.setFailedLoginCount(attempts);
            }
            appUserRepository.save(user);
        });
    }

    /** Clears the counter and stamps the login. Runs in the caller's transaction. */
    @Transactional
    public void registerSuccess(final AppUser user) {
        user.setFailedLoginCount((short) 0);
        user.setLockedUntil(null);
        user.setLastLoginAt(OffsetDateTime.now());
        appUserRepository.save(user);
    }
}
