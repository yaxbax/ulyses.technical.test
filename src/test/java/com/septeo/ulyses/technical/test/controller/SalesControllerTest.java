package com.septeo.ulyses.technical.test.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the Sales endpoints (B2/B3): pagination and filtering.
 * The data set loaded by data.sql contains 441 sales.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SalesControllerTest {

    private static final int TOTAL_SALES = 441;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // --- Pagination ---

    @Test
    void should_exposeFullMetadata_onFirstPage() throws Exception {
        // Act & Assert : body is the 10 first sales, metadata in headers
        mockMvc.perform(get("/api/sales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(10)))
                .andExpect(header().string("X-Page", "1"))
                .andExpect(header().string("X-Page-Size", "10"))
                .andExpect(header().string("X-Total-Count", String.valueOf(TOTAL_SALES)))
                .andExpect(header().string("X-Total-Pages", "45"));
    }

    @ParameterizedTest(name = "page={0} -> {1} items, X-Page={2}")
    @CsvSource({
            "2,   10, 2",    // a full middle page
            "45,  1,  45",   // 441 = 44*10 + 1 -> last page has a single element
            "999, 0,  999"   // beyond data -> empty body, metadata still correct
    })
    void should_paginate(int page, int expectedLength, int expectedPageHeader) throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/sales").param("page", String.valueOf(page)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(expectedLength)))
                .andExpect(header().string("X-Page", String.valueOf(expectedPageHeader)))
                .andExpect(header().string("X-Total-Count", String.valueOf(TOTAL_SALES)));
    }

    @ParameterizedTest(name = "page={0} -> 400")
    @ValueSource(ints = {0, -1})
    void should_returnBadRequest_when_pageInvalid(int page) throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/sales").param("page", String.valueOf(page)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    // --- Filtering ---

    @Test
    void should_returnSalesForBrand_when_brandExists() throws Exception {
        // Act & Assert : brand 1 (Renault) exists in the seed data
        mockMvc.perform(get("/api/sales/brands/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThan(0)))
                .andExpect(jsonPath("$[*].brandId", everyItem(is(1))))
                // DTO is flattened: brandName is present, the nested entity is not exposed
                .andExpect(jsonPath("$[0].brandName").exists())
                .andExpect(jsonPath("$[0].brand").doesNotExist());
    }

    @Test
    void should_returnSalesForVehicle_when_vehicleExists() throws Exception {
        // Act & Assert : vehicle 1 (Clio) exists in the seed data
        mockMvc.perform(get("/api/sales/vehicles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThan(0)))
                .andExpect(jsonPath("$[*].vehicleId", everyItem(is(1))))
                // DTO is flattened: vehicleModel is present, the nested entity is not exposed
                .andExpect(jsonPath("$[0].vehicleModel").exists())
                .andExpect(jsonPath("$[0].vehicle").doesNotExist());
    }

    @ParameterizedTest(name = "{0} -> 404")
    @ValueSource(strings = {"/api/sales/brands/9999", "/api/sales/vehicles/9999"})
    void should_returnNotFound_when_resourceDoesNotExist(String path) throws Exception {
        // Act & Assert
        mockMvc.perform(get(path))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    // --- Best-selling vehicles ---

    @Test
    void should_returnTop5_orderedBySalesCountDescending() throws Exception {
        // Act
        MvcResult mvcResult = mockMvc.perform(get("/api/sales/vehicles/bestSelling"))
                .andExpect(status().isOk())
                .andReturn();

        // Assert : 5 vehicles, informative payload, non-increasing sales count
        JsonNode body = objectMapper.readTree(mvcResult.getResponse().getContentAsString());
        assertThat(body.size()).isEqualTo(5);

        long previousCount = Long.MAX_VALUE;
        for (JsonNode vehicle : body) {
            long salesCount = vehicle.get("salesCount").asLong();
            assertThat(salesCount).isPositive();
            assertThat(salesCount).isLessThanOrEqualTo(previousCount);
            previousCount = salesCount;

            assertThat(vehicle.get("vehicleId").isNull()).isFalse();
            assertThat(vehicle.get("brand").isNull()).isFalse();
            assertThat(vehicle.get("model").isNull()).isFalse();
        }
    }

    @Test
    void should_returnBestSelling_when_dateRangeProvided() throws Exception {
        // Act & Assert : the whole data set lives in 2025
        mockMvc.perform(get("/api/sales/vehicles/bestSelling")
                        .param("startDate", "2025-01-01")
                        .param("endDate", "2025-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThan(0)));
    }

    @Test
    void should_returnBadRequest_when_startDateAfterEndDate() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/sales/vehicles/bestSelling")
                        .param("startDate", "2025-12-31")
                        .param("endDate", "2025-01-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }
}
