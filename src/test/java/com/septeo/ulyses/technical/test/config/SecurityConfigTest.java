package com.septeo.ulyses.technical.test.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the security rules (B1).
 * GET endpoints are public; POST/PUT/DELETE require an authenticated administrator.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigTest {

    private static final String BRAND_JSON = "{\"name\":\"Peugeot\",\"description\":\"French manufacturer\"}";

    @Autowired
    private MockMvc mockMvc;

    // --- Public reads ---

    @ParameterizedTest(name = "GET {0} -> 200")
    @ValueSource(strings = {"/api/brands", "/api/sales", "/api/vehicles"})
    void should_allowAnonymous_onGetEndpoints(String url) throws Exception {
        // Act & Assert
        mockMvc.perform(get(url))
                .andExpect(status().isOk());
    }

    // --- Writes without authentication ---

    @ParameterizedTest(name = "{0} {1} (anonymous) -> 401")
    @CsvSource({
            "POST,   /api/brands",
            "PUT,    /api/brands/1",
            "DELETE, /api/brands/1"
    })
    void should_returnUnauthorized_when_writeWithoutAuthentication(String method, String url) throws Exception {
        // Act & Assert : Spring Security rejects before the controller, body is irrelevant
        mockMvc.perform(request(method, url))
                .andExpect(status().isUnauthorized());
    }

    // --- Writes with an insufficient role ---

    @Test
    @WithMockUser(roles = "USER")
    void should_returnForbidden_when_postWithNonAdminRole() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BRAND_JSON))
                .andExpect(status().isForbidden());
    }

    // --- Writes with an administrator ---

    @Test
    @WithMockUser(roles = "ADMIN")
    void should_allowCreation_when_postWithAdminRole() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Citroen\",\"description\":\"French manufacturer\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void should_allowCreation_when_basicAuthWithSeededAdmin() throws Exception {
        // Act & Assert : real HTTP Basic auth (also exercises the in-memory user + BCrypt)
        mockMvc.perform(post("/api/brands")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"DS\",\"description\":\"French manufacturer\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void should_returnUnauthorized_when_basicAuthWithWrongPassword() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/brands")
                        .with(httpBasic("admin", "wrong-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BRAND_JSON))
                .andExpect(status().isUnauthorized());
    }

    /**
     * Builds a request for the given HTTP method.
     */
    private static MockHttpServletRequestBuilder request(String method, String url) {
        return switch (method) {
            case "POST" -> post(url);
            case "PUT" -> put(url);
            case "DELETE" -> delete(url);
            default -> throw new IllegalArgumentException("Unsupported method: " + method);
        };
    }
}
