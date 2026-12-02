package rw.cimis.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Bad credentials, a locked account, or a token that failed verification. Maps to 401.
 *
 * <p>The message returned to the caller is deliberately vague - never reveal whether it was
 * the username or the password that was wrong, or that an account exists at all.
 */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class AuthenticationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(final String message) {
        super(message);
    }
}
