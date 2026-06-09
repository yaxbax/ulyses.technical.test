package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.BestSellingVehicleResponse;
import com.septeo.ulyses.technical.test.dto.SalesDto;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.exception.ResourceNotFoundException;
import com.septeo.ulyses.technical.test.repository.BrandRepository;
import com.septeo.ulyses.technical.test.repository.SalesRepository;
import com.septeo.ulyses.technical.test.repository.VehicleRepository;
import com.septeo.ulyses.technical.test.utils.PagedResponse;
import com.septeo.ulyses.technical.test.utils.Pagination;
import com.septeo.ulyses.technical.test.utils.TopKSelector;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.septeo.ulyses.technical.test.utils.Constants.BEST_SELLING_LIMIT;

/**
 * Implementation of the SalesService interface.
 * This class provides the implementation for all sales-related operations.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SalesServiceImpl implements SalesService {

    private final SalesRepository salesRepository;
    private final BrandRepository brandRepository;
    private final VehicleRepository vehicleRepository;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Sales> getAllSales() {
        return salesRepository.findAll();
    }

    /**
     * {@inheritDoc}
     *
     * <p>All sales are loaded, then paginated in memory by {@link Pagination}.
     */
    @Override
    public PagedResponse<SalesDto> getSales(int page) {
        List<Sales> allSales = salesRepository.findAll();
        PagedResponse<Sales> pageOfSales = Pagination.paginate(allSales, page);
        
        List<SalesDto> content = pageOfSales.content().stream()
                .map(SalesDto::from)
                .toList();
        return new PagedResponse<>(
                content,
                pageOfSales.page(),
                pageOfSales.size(),
                pageOfSales.totalElements(),
                pageOfSales.totalPages());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<SalesDto> getSalesById(Long id) {
        return salesRepository.findById(id).map(SalesDto::from);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<SalesDto> getSalesByBrandId(Long brandId) {
        if (brandRepository.findById(brandId).isEmpty()) {
            throw new ResourceNotFoundException("Brand not found with id: " + brandId);
        }
        return salesRepository.findByBrandId(brandId).stream()
                .map(SalesDto::from)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<SalesDto> getSalesByVehicleId(Long vehicleId) {
        if (vehicleRepository.findById(vehicleId).isEmpty()) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + vehicleId);
        }
        return salesRepository.findByVehicleId(vehicleId).stream()
                .map(SalesDto::from)
                .toList();
    }

    /**
     * {@inheritDoc}
     *
     * <p>Algorithm (built to scale to millions of sales):
     * <ol>
     *   <li>load every sale once ({@code findAll}, as required by the assignment);</li>
     *   <li>in a single pass, count the sales per vehicle within the optional date range;</li>
     *   <li>select the top N vehicles with our own {@link TopKSelector} (no global sort).</li>
     * </ol>
     */
    @Override
    public List<BestSellingVehicleResponse> getBestSellingVehicles(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must not be after endDate.");
        }

        List<Sales> allSales = salesRepository.findAll();

        // Step 2: single-pass aggregation, keyed by vehicle id (not by the entity,
        // whose Lombok equals/hashCode would touch the lazy 'brand' association).
        Map<Long, VehicleSalesCount> countsByVehicle = new HashMap<>();
        for (Sales sale : allSales) {
            if (!isWithinRange(sale.getSaleDate(), startDate, endDate)) {
                continue;
            }
            Vehicle vehicle = sale.getVehicle();
            countsByVehicle
                    .computeIfAbsent(vehicle.getId(), id -> new VehicleSalesCount(vehicle))
                    .increment();
        }

        // Step 3: custom top-K selection (no Collections.sort / no SQL ORDER BY).
        List<VehicleSalesCount> top = TopKSelector.topK(
                new ArrayList<>(countsByVehicle.values()),
                BEST_SELLING_LIMIT,
                VehicleSalesCount::getCount);

        // Map to the response DTO.
        List<BestSellingVehicleResponse> result = new ArrayList<>(top.size());
        for (VehicleSalesCount entry : top) {
            Vehicle vehicle = entry.getVehicle();
            String brandName = (vehicle.getBrand() != null) ? vehicle.getBrand().getName() : null;
            result.add(new BestSellingVehicleResponse(
                    vehicle.getId(),
                    vehicle.getModel(),
                    brandName,
                    entry.getCount()));
        }
        return result;
    }

    /**
     * Tells whether a date falls within the optional (inclusive) bounds.
     */
    private boolean isWithinRange(LocalDate date, LocalDate startDate, LocalDate endDate) {
        if (startDate != null && date.isBefore(startDate)) {
            return false;
        }
        return endDate == null || !date.isAfter(endDate);
    }

    /**
     * Mutable accumulator holding a vehicle and its running sales count.
     */
    private static final class VehicleSalesCount {

        private final Vehicle vehicle;
        private long count;

        private VehicleSalesCount(Vehicle vehicle) {
            this.vehicle = vehicle;
        }

        private void increment() {
            count++;
        }

        private long getCount() {
            return count;
        }

        private Vehicle getVehicle() {
            return vehicle;
        }
    }

}
