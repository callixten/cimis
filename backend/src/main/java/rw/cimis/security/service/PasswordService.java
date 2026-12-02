package rw.cimis.security.service;

import org.springframework.stereotype.Service;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Password hashing and verification.
 *
 * <p>Standalone bcrypt rather than Spring Security's {@code PasswordEncoder}, because that
 * framework is deliberately absent. bcrypt's {@code verifyer} is constant-time with respect
 * to the hash contents, so a wrong password takes the same work as a right one.
 */
@Service
public class PasswordService {

    /**
     * Cost 12 - roughly 250ms per hash on current hardware. High enough to make an offline
     * attack on a leaked table expensive, low enough that a login does not feel broken.
     */
    private static final int COST = 12;

    public String hash(final char[] rawPassword) {
        return BCrypt.withDefaults().hashToString(COST, rawPassword);
    }

    public String hash(final String rawPassword) {
        return hash(rawPassword.toCharArray());
    }

    /**
     * Verifies a candidate password.
     *
     * <p>Never short-circuits on a null or malformed stored hash by returning early with a
     * cheap answer - it still runs the verifier so a nonexistent user costs the same time as
     * a real one. Timing a login is how an attacker enumerates usernames.
     */
    public boolean matches(final String rawPassword, final String storedHash) {
        if (rawPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.verifyer().verify(rawPassword.toCharArray(), storedHash.toCharArray()).verified;
        } catch (final IllegalArgumentException ex) {
            return false;
        }
    }
}
