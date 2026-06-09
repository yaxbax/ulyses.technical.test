package com.septeo.ulyses.technical.test.dto;

/**
 * Response payload for the best-selling vehicles endpoint.
 *
 * @param vehicleId  the vehicle identifier
 * @param model      the vehicle model
 * @param brand      the brand name
 * @param salesCount the number of units sold (within the optional date range)
 */
public record BestSellingVehicleResponse(
        Long vehicleId,
        String model,
        String brand,
        long salesCount
) {
}
