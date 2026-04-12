package pl.lucki.furniture_api.api.prices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateComponentPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.response.ComponentPriceResponse;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentVariantRepository;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserComponentPriceService")
class UserComponentPriceServiceTest {

    @Mock
    private ComponentVariantRepository componentVariantRepository;
    @Mock
    private PriceCatalogService priceCatalogService;

    @InjectMocks
    private UserComponentPriceService service;

    private ComponentEntity component;
    private ComponentVariantEntity variant;
    private PriceEntryEntity priceEntry;

    @BeforeEach
    void setUp() {
        component = new ComponentEntity();
        component.setId(10L);
        component.setCode("HINGE");
        component.setCategory("HINGE");
        component.setTranslationKey("COMPONENT.HINGE");
        component.setIsActive(true);

        priceEntry = PriceEntryEntity.builder()
                .id(100L)
                .name("HINGE GTV_STANDARD_QUIET")
                .unit("pcs")
                .currentPrice(new BigDecimal("2.50"))
                .build();

        variant = new ComponentVariantEntity();
        variant.setId(1L);
        variant.setComponent(component);
        variant.setModelCode("GTV_STANDARD_QUIET");
        variant.setAdditionalInfo(null);
        variant.setPriceEntryId(100L);
        variant.setIsActive(true);
    }

    @Nested
    @DisplayName("listAll()")
    class ListAll {

        @Test
        @DisplayName("returns all variants mapped to response DTOs")
        void returnsAllVariants() {
            when(componentVariantRepository.findAllWithComponent()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            List<ComponentPriceResponse> result = service.listAll();

            assertThat(result).hasSize(1);
            ComponentPriceResponse r = result.get(0);
            assertThat(r.getId()).isEqualTo(1L);
            assertThat(r.getComponentCode()).isEqualTo("HINGE");
            assertThat(r.getComponentName()).isEqualTo("COMPONENT.HINGE");
            assertThat(r.getCategory()).isEqualTo("HINGE");
            assertThat(r.getModelCode()).isEqualTo("GTV_STANDARD_QUIET");
            assertThat(r.getUnit()).isEqualTo("pcs");
            assertThat(r.getPricePerUnit()).isEqualByComparingTo("2.50");
            assertThat(r.isPriceConfigured()).isTrue();
            assertThat(r.isComponentActive()).isTrue();
            assertThat(r.isVariantActive()).isTrue();
            assertThat(r.getPriceEntryId()).isEqualTo(100L);
        }

        @Test
        @DisplayName("returns empty list when no variants exist")
        void returnsEmptyList() {
            when(componentVariantRepository.findAllWithComponent()).thenReturn(List.of());
            when(priceCatalogService.findPricesBatch(anyList())).thenReturn(Map.of());

            List<ComponentPriceResponse> result = service.listAll();

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("handles missing price entry gracefully — pricePerUnit=null, unit=null")
        void handlesMissingPriceEntry() {
            when(componentVariantRepository.findAllWithComponent()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList())).thenReturn(Map.of());

            List<ComponentPriceResponse> result = service.listAll();

            assertThat(result).hasSize(1);
            assertThat(result.get(0)).extracting(
                    ComponentPriceResponse::getPricePerUnit,
                    ComponentPriceResponse::getUnit,
                    ComponentPriceResponse::isPriceConfigured)
                    .containsExactly(null, null, false);
        }

        @Test
        @DisplayName("reflects component inactive flag in response")
        void reflectsComponentInactive() {
            component.setIsActive(false);
            when(componentVariantRepository.findAllWithComponent()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            ComponentPriceResponse r = service.listAll().get(0);

            assertThat(r.isComponentActive()).isFalse();
        }

        @Test
        @DisplayName("reflects variant inactive flag in response")
        void reflectsVariantInactive() {
            variant.setIsActive(false);
            when(componentVariantRepository.findAllWithComponent()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            ComponentPriceResponse r = service.listAll().get(0);

            assertThat(r.isVariantActive()).isFalse();
        }

        @Test
        @DisplayName("passes distinct priceEntryIds to batch lookup")
        void passesBatchPriceIds() {
            ComponentVariantEntity variant2 = new ComponentVariantEntity();
            variant2.setId(2L);
            variant2.setComponent(component);
            variant2.setModelCode("GTV_SILENT_SOFT");
            variant2.setPriceEntryId(100L); // same price entry
            variant2.setIsActive(true);

            when(componentVariantRepository.findAllWithComponent())
                    .thenReturn(List.of(variant, variant2));
            when(priceCatalogService.findPricesBatch(List.of(100L)))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            List<ComponentPriceResponse> result = service.listAll();

            assertThat(result).hasSize(2);
            verify(priceCatalogService).findPricesBatch(List.of(100L));
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("updates price and returns updated response")
        void updatesPrice() {
            BigDecimal newPrice = new BigDecimal("3.00");
            PriceEntryEntity updatedEntry = PriceEntryEntity.builder()
                    .id(100L).unit("pcs").currentPrice(newPrice).build();

            when(componentVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(100L, newPrice)).thenReturn(updatedEntry);

            ComponentPriceResponse result = service.update(1L,
                    UpdateComponentPriceRequest.builder().pricePerUnit(newPrice).build());

            assertThat(result.getPricePerUnit()).isEqualByComparingTo("3.00");
            assertThat(result.isPriceConfigured()).isTrue();
            assertThat(result.getComponentCode()).isEqualTo("HINGE");
            assertThat(result.getModelCode()).isEqualTo("GTV_STANDARD_QUIET");
            verify(priceCatalogService).updatePrice(100L, newPrice);
        }

        @Test
        @DisplayName("throws IllegalArgumentException when variant not found")
        void throwsWhenNotFound() {
            when(componentVariantRepository.findById(anyLong())).thenReturn(Optional.empty());

            BaseNotFoundException exception = assertThrows(BaseNotFoundException.class,
                    () -> service.update(99L,
                            UpdateComponentPriceRequest.builder()
                                    .pricePerUnit(new BigDecimal("5.00")).build()));

            assertEquals("ex.component.variant.not.found", exception.getCode());
            assertEquals("Component variant not found: 99", exception.getLogMessage());
        }

        @Test
        @DisplayName("delegates to priceCatalogService with correct variantId and price")
        void delegatesToCatalogService() {
            BigDecimal newPrice = new BigDecimal("7.50");
            PriceEntryEntity updatedEntry = PriceEntryEntity.builder()
                    .id(100L).unit("pcs").currentPrice(newPrice).build();

            when(componentVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(100L, newPrice)).thenReturn(updatedEntry);

            service.update(1L, UpdateComponentPriceRequest.builder().pricePerUnit(newPrice).build());

            verify(priceCatalogService).updatePrice(100L, newPrice);
        }
    }
}
