package com.septeo.ulyses.technical.test.exception;

/**
 * Thrown when a requested resource cannot be found.
 * Mapped to an HTTP 404 response by {@link GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
