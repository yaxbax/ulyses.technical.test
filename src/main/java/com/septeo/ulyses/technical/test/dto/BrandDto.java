package com.septeo.ulyses.technical.test.dto;

import com.septeo.ulyses.technical.test.entity.Brand;

import java.util.List;

/**
 * Response DTO for a brand. Exposes a self-contained view (no JPA entity, no lazy
 * proxy), which is safe to cache and to serialize outside of a persistence session.
 *
 * @param id          the brand identifier
 * @param name        the brand name
 * @param description the brand description
 * @param vehicles    the brand's vehicles
 */
public record BrandDto(
        Long id,
        String name,
        String description,
        List<VehicleDto> vehicles
) {

    /**
     * Builds a {@link BrandDto} from a {@link Brand} entity.
     * Must be called within an active persistence session (it reads the lazy
     * {@code vehicles} association).
     */
    public static BrandDto from(Brand brand) {
        List<VehicleDto> vehicles = (brand.getVehicles() == null)
                ? List.of()
                : brand.getVehicles().stream().map(VehicleDto::from).toList();
        return new BrandDto(brand.getId(), brand.getName(), brand.getDescription(), vehicles);
    }
}
