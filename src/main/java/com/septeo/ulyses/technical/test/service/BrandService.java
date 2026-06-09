package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.BrandDto;
import com.septeo.ulyses.technical.test.entity.Brand;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Brand operations.
 */
public interface BrandService {

    /**
     * Get all brands (served from the cache when fresh).
     *
     * @return a list of all brands as DTOs
     */
    List<BrandDto> getAllBrands();

    /**
     * Get a brand by its ID (served from the cache when fresh).
     *
     * @param id the ID of the brand to find
     * @return an Optional containing the brand DTO if found, or empty if not found
     */
    Optional<BrandDto> getBrandById(Long id);

    /**
     * Save a brand and invalidate the affected cache entries.
     *
     * @param brand the brand to save
     * @return the saved brand as a DTO
     */
    BrandDto saveBrand(Brand brand);

    /**
     * Delete a brand by its ID and invalidate the affected cache entries.
     *
     * @param id the ID of the brand to delete
     */
    void deleteBrand(Long id);

}
