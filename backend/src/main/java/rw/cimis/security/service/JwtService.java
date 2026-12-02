package rw.cimis.security.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rw.cimis.security.config.SecurityProperties;
import rw.cimis.security.domain.AppUser;
import rw.cimis.security.domain.EUserRole;
import rw.cimis.security.model.CurrentUserContext;

/**
 * Issues and verifies session tokens.
 *
 * <p>With Spring Security absent, this class and {@code JwtAuthFilter} own what the framework
 * normally would:
 *
 * <ul>
 *   <li><b>The algorithm is pinned.</b> {@code verifyWith(SecretKey)} accepts only MAC algorithms
 *       and rejects {@code alg: none} and algorithm confusion. Never widen this to a parser that
 *       resolves the algorithm from the token itself.
 *   <li><b>Tokens are revocable.</b> {@code tokenVersion} is compared with the user's stored value
 *       on every request; there is no session registry to evict otherwise.
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_DISTRICT = "districtId";
    private static final String CLAIM_SECTOR = "sectorId";
    private static final String CLAIM_SCHOOL = "schoolId";
    private static final String CLAIM_TOKEN_VERSION = "tokenVersion";

    private static final int MIN_KEY_BYTES = 32;

    private final SecurityProperties properties;

    public String issue(final AppUser user) {
        final Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getUsername())
                .claim(CLAIM_USER_ID, user.getId().toString())
                .claim(CLAIM_ROLE, user.getRole().name())
                .claim(CLAIM_DISTRICT, str(user.getDistrictId()))
                .claim(CLAIM_SECTOR, str(user.getSectorId()))
                .claim(CLAIM_SCHOOL, str(user.getSchoolId()))
                .claim(CLAIM_TOKEN_VERSION, user.getTokenVersion())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(properties.getJwt().getExpirationSeconds())))
                .signWith(signingKey())
                .compact();
    }

    /** Verifies signature and expiry; null if the token is unusable for any reason. */
    public Claims verify(final String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey())
                    .clockSkewSeconds(properties.getJwt().getClockSkewSeconds())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (final JwtException | IllegalArgumentException ex) {
            log.debug("[Security] - TOKEN_REJECTED: {}", ex.getMessage());
            return null;
        }
    }

    /** @throws IllegalArgumentException if a claim has the wrong shape (the filter answers 401) */
    public CurrentUserContext toContext(final Claims claims) {
        return new CurrentUserContext(
                UUID.fromString(claims.get(CLAIM_USER_ID, String.class)),
                claims.getSubject(),
                EUserRole.valueOf(claims.get(CLAIM_ROLE, String.class)),
                uuid(claims.get(CLAIM_DISTRICT, String.class)),
                uuid(claims.get(CLAIM_SECTOR, String.class)),
                uuid(claims.get(CLAIM_SCHOOL, String.class)));
    }

    public int tokenVersionOf(final Claims claims) {
        final Integer version = claims.get(CLAIM_TOKEN_VERSION, Integer.class);
        return version == null ? -1 : version;
    }

    private static String str(final UUID id) {
        return id == null ? null : id.toString();
    }

    private static UUID uuid(final String value) {
        return value == null ? null : UUID.fromString(value);
    }

    /**
     * A Base64 secret of at least 32 bytes is used as given; anything else is SHA-256 hashed to
     * 32 bytes, so a short development secret works without weakening a real one.
     */
    private SecretKey signingKey() {
        final String secret = properties.getJwt().getSecret();
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "app.security.jwt.secret is not set. Generate one with: openssl rand -base64 48");
        }
        try {
            final byte[] decoded = Base64.getDecoder().decode(secret);
            if (decoded.length >= MIN_KEY_BYTES) {
                return Keys.hmacShaKeyFor(decoded);
            }
        } catch (final IllegalArgumentException ignored) {
            // Not Base64; fall through to the hashing path.
        }
        try {
            return Keys.hmacShaKeyFor(MessageDigest.getInstance("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8)));
        } catch (final NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable on this JVM", ex);
        }
    }
}
