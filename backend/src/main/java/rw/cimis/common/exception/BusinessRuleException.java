package rw.cimis.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * The request is well-formed but a rule forbids it - recording a lesson for a topic outside the
 * assignment's syllabus, validating a record that is not pending. Maps to 400.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessRuleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(final String message) {
        super(message);
    }
}
