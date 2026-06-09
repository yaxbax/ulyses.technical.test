package com.septeo.ulyses.technical.test.filter;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link RequestLoggingFilter}.
 * A Logback {@link ListAppender} attached to the {@code api.access} logger captures
 * the emitted line, so no real file or Spring context is required.
 */
class RequestLoggingFilterTest {

    private final RequestLoggingFilter filter = new RequestLoggingFilter();

    private Logger accessLogger;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        accessLogger = (Logger) LoggerFactory.getLogger("api.access");
        appender = new ListAppender<>();
        appender.start();
        accessLogger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        accessLogger.detachAppender(appender);
    }

    @ParameterizedTest(name = "{0} {4} -> {3}")
    @CsvSource({
            // method, uri, query (empty if none), status, expectedUrl
            "GET,    /api/sales,    page=2, 200, /api/sales?page=2",
            "DELETE, /api/brands/1, ,       204, /api/brands/1",
            "POST,   /api/brands,   ,       401, /api/brands"
    })
    void should_logRequestLine(String method, String uri, String query, int status, String expectedUrl)
            throws Exception {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest(method, uri);
        if (query != null && !query.isBlank()) {
            request.setQueryString(query);
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(status);
        MockFilterChain chain = new MockFilterChain();

        // Act
        filter.doFilter(request, response, chain);

        // Assert : one line with method, URL (+query if any), status and a duration in ms
        assertThat(appender.list).hasSize(1);
        String line = appender.list.get(0).getFormattedMessage();
        assertThat(line)
                .contains(method)
                .contains(expectedUrl)
                .contains(String.valueOf(status))
                .containsPattern("\\d+ms");

        // No query string -> no '?' should appear in the logged URL
        if (query == null || query.isBlank()) {
            assertThat(line).doesNotContain("?");
        }
    }
}
