package com.septeo.ulyses.technical.test.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;

/**
 * Centralized exception handling for all REST controllers.
 *
 * <p>Translates application exceptions into consistent {@link ApiError} responses and
 * logs them at the appropriate level:
 * <ul>
 *   <li>client errors (4xx) at {@code WARN} — they are caused by the caller, not a bug;</li>
 *   <li>unexpected server errors (5xx) at {@code ERROR} with the full stack trace.</li>
 * </ul>
 *
 * <p>Extends {@link ResponseEntityExceptionHandler} so the standard Spring MVC
 * exceptions (type mismatch, unreadable body, unsupported method…) keep their
 * proper 4xx handling instead of being swallowed by the generic 500 fallback.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Missing resource -> HTTP 404 (client error, logged at WARN).
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Invalid argument (e.g. an out-of-range page number) -> HTTP 400 (logged at WARN).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Invalid request: {}", ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Any other (unexpected) exception -> HTTP 500, logged at ERROR with its stack trace.
     * The client only receives a generic message: internal details are not leaked.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex) {
        log.error("Unexpected error while handling the request", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message) {
        ApiError body = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message);
        return ResponseEntity.status(status).body(body);
    }
}
