package rw.cimis.common.dto;

import java.time.Instant;
import java.util.Map;

import lombok.Builder;
import lombok.Getter;

/** Single error shape for every failure the API returns. */
@Getter
@Builder
public class ErrorResponseDto {

    private Instant timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    /** Field name to message, populated only for bean-validation failures. */
    private Map<String, String> validationErrors;
}
