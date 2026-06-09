package com.septeo.ulyses.technical.test.controller;

import com.septeo.ulyses.technical.test.dto.BestSellingVehicleResponse;
import com.septeo.ulyses.technical.test.dto.SalesDto;
import com.septeo.ulyses.technical.test.service.SalesService;
import com.septeo.ulyses.technical.test.utils.PagedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

import static com.septeo.ulyses.technical.test.utils.Constants.DEFAULT_PAGE;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SalesController {
    private final SalesService salesService;

    /**
     * Returns a page of sales (10 items per page). The body is the list of sales;
     * the pagination metadata is exposed through HTTP response headers
     * ({@code X-Total-Count}, {@code X-Total-Pages}, {@code X-Page}, {@code X-Page-Size}).
     *
     * @param page the 1-based page number (optional, defaults to the first page)
     * @return the requested page of sales
     */
    @GetMapping
    public ResponseEntity<List<SalesDto>> getAllSales(
            @RequestParam(name = "page", required = false) Integer page) {
        int pageNumber = (page == null) ? DEFAULT_PAGE : page;
        PagedResponse<SalesDto> result = salesService.getSales(pageNumber);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(result.totalElements()))
                .header("X-Total-Pages", String.valueOf(result.totalPages()))
                .header("X-Page", String.valueOf(result.page()))
                .header("X-Page-Size", String.valueOf(result.size()))
                .body(result.content());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalesDto> getSalesById(@PathVariable Long id) {
        return salesService.getSalesById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Returns all sales for a given brand.
     *
     * @param brandId the brand ID
     * @return the brand's sales as DTOs (404 if the brand does not exist)
     */
    @GetMapping("/brands/{brandId}")
    public ResponseEntity<List<SalesDto>> getSalesByBrand(@PathVariable Long brandId) {
        return ResponseEntity.ok(salesService.getSalesByBrandId(brandId));
    }

    /**
     * Returns all sales for a given vehicle.
     *
     * @param vehicleId the vehicle ID
     * @return the vehicle's sales as DTOs (404 if the vehicle does not exist)
     */
    @GetMapping("/vehicles/{vehicleId}")
    public ResponseEntity<List<SalesDto>> getSalesByVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(salesService.getSalesByVehicleId(vehicleId));
    }

    /**
     * Returns the top 5 best-selling vehicles (by number of units sold),
     * optionally restricted to a sale-date range.
     *
     * @param startDate optional inclusive lower bound (ISO date, e.g. 2025-01-01)
     * @param endDate   optional inclusive upper bound (ISO date)
     * @return the best-selling vehicles, highest sales count first
     */
    @GetMapping("/vehicles/bestSelling")
    public ResponseEntity<List<BestSellingVehicleResponse>> getBestSellingVehicles(
            @RequestParam(name = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(salesService.getBestSellingVehicles(startDate, endDate));
    }

}
