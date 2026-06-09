package com.septeo.ulyses.technical.test.dto;

import com.septeo.ulyses.technical.test.entity.Vehicle;

/**
 * Response DTO for a vehicle, used as a nested element of {@link BrandDto}.
 *
 * @param id    the vehicle identifier
 * @param model the vehicle model
 * @param year  the model year
 * @param color the vehicle color
 */
public record VehicleDto(
        Long id,
        String model,
        String year,
        String color
) {

    /**
     * Builds a {@link VehicleDto} from a {@link Vehicle} entity.
     */
    public static VehicleDto from(Vehicle vehicle) {
        return new VehicleDto(
                vehicle.getId(),
                vehicle.getModel(),
                vehicle.getYear(),
                vehicle.getColor());
    }
}
