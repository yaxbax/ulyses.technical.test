package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.BestSellingVehicleResponse;
import com.septeo.ulyses.technical.test.dto.SalesDto;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.utils.PagedResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Sales operations.
 */
public interface SalesService {

    List<Sales> getAllSales();

    /**
     * Get a single page of sales (in-memory pagination, 10 items per page).
     *
     * @param page the requested page number (1-based)
     * @return a paginated view of the sales as DTOs
     */
    PagedResponse<SalesDto> getSales(int page);

    /**
     * Get a sales by its ID.
     *
     * @param id the ID of the sales to find
     * @return an Optional containing the sales DTO if found, or empty if not found
     */
    Optional<SalesDto> getSalesById(Long id);

    /**
     * Get all sales for a given brand.
     *
     * @param brandId the ID of the brand
     * @return the brand's sales as DTOs
     * @throws com.septeo.ulyses.technical.test.exception.ResourceNotFoundException if the brand does not exist
     */
    List<SalesDto> getSalesByBrandId(Long brandId);

    /**
     * Get all sales for a given vehicle.
     *
     * @param vehicleId the ID of the vehicle
     * @return the vehicle's sales as DTOs
     * @throws com.septeo.ulyses.technical.test.exception.ResourceNotFoundException if the vehicle does not exist
     */
    List<SalesDto> getSalesByVehicleId(Long vehicleId);

    /**
     * Get the best-selling vehicles (by number of units sold), limited to the
     * {@link com.septeo.ulyses.technical.test.utils.Constants#BEST_SELLING_LIMIT top N}.
     *
     * @param startDate optional inclusive lower bound on the sale date (may be {@code null})
     * @param endDate   optional inclusive upper bound on the sale date (may be {@code null})
     * @return the best-selling vehicles, highest sales count first
     * @throws IllegalArgumentException if {@code startDate} is after {@code endDate}
     */
    List<BestSellingVehicleResponse> getBestSellingVehicles(LocalDate startDate, LocalDate endDate);

}
