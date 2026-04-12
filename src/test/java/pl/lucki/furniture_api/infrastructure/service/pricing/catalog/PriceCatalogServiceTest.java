package pl.lucki.furniture_api.infrastructure.service.pricing.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.pricing.catalog.PriceEntryRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("PriceCatalogService")
class PriceCatalogServiceTest {

    @Mock
    private PriceEntryRepository priceEntryRepository;

    @InjectMocks
    private PriceCatalogService service;

    @Nested
    @DisplayName("findAllPaged()")
    class FindAllPaged {

        @Test
        @DisplayName("should use active search when name filter and activeOnly are both set")
        void shouldUseActiveSearchWhenNameAndActiveOnlyAreSet() {
            // arrange
            Pageable pageable = PageRequest.of(0, 10);
            PriceEntryEntity activeEntry = PriceEntryEntity.builder().id(1L).name("Test active").isActive(true).build();
            when(priceEntryRepository.searchActiveByName("Test", pageable))
                    .thenReturn(new PageImpl<>(List.of(activeEntry), pageable, 1));

            // act
            var result = service.findAllPaged("Test", true, pageable);

            // assert
            assertThat(result.getContent()).singleElement().extracting(PriceEntryEntity::getId).isEqualTo(1L);
            verify(priceEntryRepository).searchActiveByName("Test", pageable);
        }

        @Test
        @DisplayName("should use regular search when activeOnly is false")
        void shouldUseRegularSearchWhenActiveOnlyIsFalse() {
            // arrange
            Pageable pageable = PageRequest.of(0, 10);
            PriceEntryEntity entry = PriceEntryEntity.builder().id(2L).name("Test mixed").isActive(false).build();
            when(priceEntryRepository.searchByName("Test", pageable))
                    .thenReturn(new PageImpl<>(List.of(entry), pageable, 1));

            // act
            var result = service.findAllPaged("Test", false, pageable);

            // assert
            assertThat(result.getContent()).singleElement().extracting(PriceEntryEntity::getId).isEqualTo(2L);
            verify(priceEntryRepository).searchByName("Test", pageable);
        }
    }
}
