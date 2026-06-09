package com.septeo.ulyses.technical.test.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the Vehicle endpoints.
 * Notably verifies that serializing the Vehicle entity no longer triggers the
 * infinite Brand &harr; Vehicle JSON recursion (broken by {@code @JsonIgnoreProperties}).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void should_returnVehiclesWithBrand_withoutInfiniteRecursion() throws Exception {
        // Act & Assert : the brand is present, but its 'vehicles' list is not
        // serialized back (which is what used to cause the infinite recursion).
        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThan(0)))
                .andExpect(jsonPath("$[0].brand.id").exists())
                .andExpect(jsonPath("$[0].brand.name").exists())
                .andExpect(jsonPath("$[0].brand.vehicles").doesNotExist());
    }

    @Test
    void should_returnVehicleById_withoutInfiniteRecursion() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/vehicles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.brand.id").exists())
                .andExpect(jsonPath("$.brand.vehicles").doesNotExist());
    }
}