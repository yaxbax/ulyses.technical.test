package com.septeo.ulyses.technical.test.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Logs every incoming HTTP request and its outgoing response to a dedicated file.
 *
 * <p>The output is routed by the {@code api.access} logger (see
 * {@code logback-spring.xml}) to {@code logs/api-access.log}. Each line contains:
 * <ul>
 *   <li>the request date and time;</li>
 *   <li>the HTTP method;</li>
 *   <li>the request URL (with query string);</li>
 *   <li>the response status code;</li>
 *   <li>the processing time in milliseconds.</li>
 * </ul>
 *
 * <p>Registered with the highest precedence so it wraps the whole filter chain
 * (including Spring Security): the measured time covers the full processing and
 * the logged status is the final one (e.g. 401/403 are captured too).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger("api.access");

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

    private static final long NANOS_PER_MILLI = 1_000_000L;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long startNanos = System.nanoTime();
        LocalDateTime receivedAt = LocalDateTime.now();

        try {
            filterChain.doFilter(request, response);
        } finally {
            long processingTimeMs = (System.nanoTime() - startNanos) / NANOS_PER_MILLI;
            log.info("{} | {} | {} | {} | {}ms",
                    receivedAt.format(TIMESTAMP_FORMAT),
                    request.getMethod(),
                    buildUrl(request),
                    response.getStatus(),
                    processingTimeMs);
        }
    }

    /**
     * Builds the request URL, appending the query string when present.
     */
    private String buildUrl(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String queryString = request.getQueryString();
        return (queryString == null) ? uri : uri + "?" + queryString;
    }
}
