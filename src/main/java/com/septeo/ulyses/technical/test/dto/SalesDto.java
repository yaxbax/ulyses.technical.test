package com.septeo.ulyses.technical.test.dto;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response DTO for a sale. Exposes a flattened, API-friendly view that does not
 * leak the JPA entity graph (no nested managed entities, no lazy associations).
 *
 * @param id           the sale identifier
 * @param saleDate     the date of the sale
 * @param price        the sale price
 * @param vehicleId    the sold vehicle identifier
 * @param vehicleModel the sold vehicle model
 * @param brandId      the brand identifier
 * @param brandName    the brand name
 */
public record SalesDto(
        Long id,
        LocalDate saleDate,
        BigDecimal price,
        Long vehicleId,
        String vehicleModel,
        Long brandId,
        String brandName
) {

    /**
     * Builds a {@link SalesDto} from a {@link Sales} entity.
     */
    public static SalesDto from(Sales sale) {
        Vehicle vehicle = sale.getVehicle();
        Brand brand = (vehicle != null) ? vehicle.getBrand() : null;
        return new SalesDto(
                sale.getId(),
                sale.getSaleDate(),
                sale.getPrice(),
                (vehicle != null) ? vehicle.getId() : null,
                (vehicle != null) ? vehicle.getModel() : null,
                (brand != null) ? brand.getId() : null,
                (brand != null) ? brand.getName() : null);
    }
}
