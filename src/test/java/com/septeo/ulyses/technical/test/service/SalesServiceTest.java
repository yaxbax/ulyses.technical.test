package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.BestSellingVehicleResponse;
import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.repository.SalesRepository;
import com.septeo.ulyses.technical.test.support.TestEntities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the best-selling logic of {@link SalesServiceImpl}.
 * The repository is mocked, so no database is involved.
 */
@ExtendWith(MockitoExtension.class)
class SalesServiceTest {

    private static final Brand RENAULT = brand(1L, "Renault");

    private static final Vehicle CLIO = vehicle(1L, "Clio", RENAULT);
    private static final Vehicle MEGANE = vehicle(2L, "Megane", RENAULT);
    private static final Vehicle CAPTUR = vehicle(3L, "Captur", RENAULT);

    @Mock
    private SalesRepository salesRepository;

    @InjectMocks
    private SalesServiceImpl salesService;

    @Test
    void should_rankVehiclesBySalesCountDescending() {
        // Arrange : Clio x3, Megane x2, Captur x1
        List<Sales> sales = new ArrayList<>();
        sales.addAll(salesOf(CLIO, 3, LocalDate.of(2025, 1, 1)));
        sales.addAll(salesOf(MEGANE, 2, LocalDate.of(2025, 1, 1)));
        sales.addAll(salesOf(CAPTUR, 1, LocalDate.of(2025, 1, 1)));
        when(salesRepository.findAll()).thenReturn(sales);

        // Act
        List<BestSellingVehicleResponse> result = salesService.getBestSellingVehicles(null, null);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).extracting(BestSellingVehicleResponse::vehicleId)
                .containsExactly(1L, 2L, 3L);
        assertThat(result).extracting(BestSellingVehicleResponse::salesCount)
                .containsExactly(3L, 2L, 1L);
        assertThat(result.get(0).brand()).isEqualTo("Renault");
        assertThat(result.get(0).model()).isEqualTo("Clio");
    }

    @Test
    void should_countOnlySalesWithinDateRange() {
        // Arrange : Clio sold once in January and once in March; Megane once in January
        List<Sales> sales = new ArrayList<>();
        sales.add(sale(CLIO, LocalDate.of(2025, 1, 5)));
        sales.add(sale(CLIO, LocalDate.of(2025, 3, 5)));
        sales.add(sale(MEGANE, LocalDate.of(2025, 1, 20)));
        when(salesRepository.findAll()).thenReturn(sales);

        // Act : only January (inclusive)
        List<BestSellingVehicleResponse> result = salesService.getBestSellingVehicles(
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

        // Assert : Clio and Megane each counted once in January
        assertThat(result).hasSize(2);
        assertThat(result).allSatisfy(r -> assertThat(r.salesCount()).isEqualTo(1L));
    }

    @Test
    void should_throw_when_startDateIsAfterEndDate() {
        // Act & Assert
        assertThatThrownBy(() -> salesService.getBestSellingVehicles(
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 1, 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("startDate");
    }

    // --- Test data factories ---

    private static Brand brand(Long id, String name) {
        return TestEntities.brand(id, name);
    }

    private static Vehicle vehicle(Long id, String model, Brand brand) {
        return TestEntities.vehicle(id, model, brand);
    }

    private static Sales sale(Vehicle vehicle, LocalDate date) {
        return TestEntities.sale(vehicle, date, BigDecimal.valueOf(10_000));
    }

    private static List<Sales> salesOf(Vehicle vehicle, int count, LocalDate date) {
        List<Sales> sales = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            sales.add(sale(vehicle, date));
        }
        return sales;
    }
}
