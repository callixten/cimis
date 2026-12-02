package rw.cimis.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Authenticated, but not allowed - wrong role for the endpoint, or a request reaching across
 * the caller's organisational scope. Maps to 403.
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class AccessDeniedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AccessDeniedException(final String message) {
        super(message);
    }
}
