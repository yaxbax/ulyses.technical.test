package com.septeo.ulyses.technical.test.service;

import com.septeo.ulyses.technical.test.dto.BrandDto;
import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.repository.BrandRepository;
import com.septeo.ulyses.technical.test.support.TestEntities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the caching behaviour of {@link BrandServiceImpl}.
 * The repository is mocked, so the number of repository calls reveals cache hits/misses.
 */
@ExtendWith(MockitoExtension.class)
class BrandServiceTest {

    private static final long TTL_SECONDS = 60L;

    @Mock
    private BrandRepository brandRepository;

    private BrandServiceImpl brandService;

    @BeforeEach
    void setUp() {
        brandService = new BrandServiceImpl(brandRepository, TTL_SECONDS);
    }

    @Test
    void should_serveGetAllBrandsFromCache_callingRepositoryOnce() {
        // Arrange
        when(brandRepository.findAll()).thenReturn(List.of(brand(1L, "Renault")));

        // Act : two reads within the TTL
        brandService.getAllBrands();
        List<BrandDto> second = brandService.getAllBrands();

        // Assert : repository hit only once, data still correct
        verify(brandRepository, times(1)).findAll();
        assertThat(second).hasSize(1);
        assertThat(second.get(0).name()).isEqualTo("Renault");
    }

    @Test
    void should_serveGetByIdFromCache_callingRepositoryOnce() {
        // Arrange
        when(brandRepository.findById(1L)).thenReturn(Optional.of(brand(1L, "Renault")));

        // Act
        brandService.getBrandById(1L);
        Optional<BrandDto> second = brandService.getBrandById(1L);

        // Assert
        verify(brandRepository, times(1)).findById(1L);
        assertThat(second).isPresent();
        assertThat(second.get().id()).isEqualTo(1L);
    }

    @Test
    void should_invalidateAllBrandsCache_afterSave() {
        // Arrange
        when(brandRepository.findAll()).thenReturn(List.of(brand(1L, "Renault")));
        when(brandRepository.save(any())).thenReturn(brand(2L, "Opel"));

        // Act : read (cached), write (invalidates), read again (reloads)
        brandService.getAllBrands();
        brandService.saveBrand(brand(3L, "Citroen"));
        brandService.getAllBrands();

        // Assert : the list was reloaded after the write
        verify(brandRepository, times(2)).findAll();
    }

    @Test
    void should_invalidateByIdCache_afterDelete() {
        // Arrange
        when(brandRepository.findById(1L)).thenReturn(Optional.of(brand(1L, "Renault")));

        // Act : read (cached), delete (invalidates), read again (reloads)
        brandService.getBrandById(1L);
        brandService.deleteBrand(1L);
        brandService.getBrandById(1L);

        // Assert
        verify(brandRepository, times(2)).findById(1L);
    }

    private static Brand brand(Long id, String name) {
        return TestEntities.brand(id, name);
    }
}
