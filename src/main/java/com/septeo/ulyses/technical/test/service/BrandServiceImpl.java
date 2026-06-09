package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.BrandDto;
import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.repository.BrandRepository;
import com.septeo.ulyses.technical.test.utils.ExpiringCache;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of the BrandService interface.
 *
 * <p>Read operations are served through a hand-written {@link ExpiringCache} (TTL-based,
 * thread-safe). Write operations invalidate the affected cache entries so that a
 * subsequent read does not return stale data while the TTL has not elapsed.
 */
@Service
@Transactional
public class BrandServiceImpl implements BrandService {

    /**
     * Single key used for the "all brands" cache (there is only one such list).
     */
    private static final String ALL_BRANDS_KEY = "ALL";

    private final BrandRepository brandRepository;

    private final ExpiringCache<Long, BrandDto> brandByIdCache;
    private final ExpiringCache<String, List<BrandDto>> allBrandsCache;

    public BrandServiceImpl(BrandRepository brandRepository,
                            @Value("${app.cache.brand.ttl-seconds:60}") long ttlSeconds) {
        this.brandRepository = brandRepository;
        long ttlMillis = ttlSeconds * 1000L;
        this.brandByIdCache = new ExpiringCache<>(ttlMillis);
        this.allBrandsCache = new ExpiringCache<>(ttlMillis);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<BrandDto> getAllBrands() {
        return allBrandsCache.get(ALL_BRANDS_KEY,
                () -> brandRepository.findAll().stream()
                        .map(BrandDto::from)
                        .toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<BrandDto> getBrandById(Long id) {
        BrandDto brand = brandByIdCache.get(id,
                () -> brandRepository.findById(id).map(BrandDto::from).orElse(null));
        return Optional.ofNullable(brand);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BrandDto saveBrand(Brand brand) {
        Brand saved = brandRepository.save(brand);
        BrandDto dto = BrandDto.from(saved);
        invalidateCaches(saved.getId());
        return dto;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteBrand(Long id) {
        brandRepository.deleteById(id);
        invalidateCaches(id);
    }

    /**
     * Evicts the cached single brand (if any) and the cached list of all brands.
     */
    private void invalidateCaches(Long brandId) {
        if (brandId != null) {
            brandByIdCache.invalidate(brandId);
        }
        allBrandsCache.invalidateAll();
    }
}
