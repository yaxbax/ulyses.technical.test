package com.septeo.ulyses.technical.test.exception;

import java.time.Instant;

/**
 * Standard error payload returned by the API for handled exceptions.
 *
 * @param timestamp the moment the error was produced
 * @param status    the HTTP status code
 * @param error     the HTTP status reason phrase (e.g. "Not Found")
 * @param message   a human-readable description of the error
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message
) {
}
