package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Vehicle;
import com.septeo.ulyses.technical.test.repository.BrandRepository;
import com.septeo.ulyses.technical.test.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of the VehicleService interface.
 * This class provides the implementation for all vehicle-related operations.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final BrandRepository brandRepository;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findById(id);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Resolves and validates the referenced brand before saving, so the vehicle
     * is always attached to an existing, managed {@link Brand}.
     */
    @Override
    public Vehicle saveVehicle(Vehicle vehicle) {
        Brand brand = resolveBrand(vehicle);
        vehicle.setBrand(brand);
        return vehicleRepository.save(vehicle);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteVehicle(Long id) {
        vehicleRepository.deleteById(id);
    }

    /**
     * Loads the managed brand referenced by the vehicle.
     *
     * @throws IllegalArgumentException if no brand is referenced or it does not exist
     */
    private Brand resolveBrand(Vehicle vehicle) {
        if (vehicle.getBrand() == null || vehicle.getBrand().getId() == null) {
            throw new IllegalArgumentException("A vehicle must reference an existing brand.");
        }
        Long brandId = vehicle.getBrand().getId();
        return brandRepository.findById(brandId)
                .orElseThrow(() -> new IllegalArgumentException("Brand not found with id: " + brandId));
    }
}
