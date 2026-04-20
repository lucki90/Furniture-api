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
import pl.lucki.furniture_api.api.prices.dto.response.JobPriceResponse;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobVariantRepository;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserJobPriceService")
class UserJobPriceServiceTest {

    @Mock
    private JobVariantRepository jobVariantRepository;
    @Mock
    private PriceCatalogService priceCatalogService;

    @InjectMocks
    private UserJobPriceService service;

    private JobEntity job;
    private JobVariantEntity variant;
    private PriceEntryEntity priceEntry;

    @BeforeEach
    void setUp() {
        job = new JobEntity();
        job.setId(10L);
        job.setCode("BOARD_CUTTING");
        job.setCategory("CUTTING");
        job.setTranslationKey("JOB.BOARD_CUTTING");
        job.setIsActive(true);

        priceEntry = PriceEntryEntity.builder()
                .id(100L)
                .name("BOARD_CUTTING NORMAL_LESS_THAN_20")
                .unit("m")
                .currentPrice(new BigDecimal("12.50"))
                .build();

        variant = new JobVariantEntity();
        variant.setId(1L);
        variant.setJob(job);
        variant.setVariantCode("NORMAL_LESS_THAN_20");
        variant.setUnit("m");
        variant.setThicknessThresholdMm(20);
        variant.setPriceEntryId(100L);
        variant.setIsActive(true);
    }

    @Nested
    @DisplayName("listAll()")
    class ListAll {

        @Test
        @DisplayName("returns all variants mapped to response DTOs")
        void returnsAllVariants() {
            when(jobVariantRepository.findAllWithJob()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            List<JobPriceResponse> result = service.listAll();

            assertThat(result).hasSize(1);
            JobPriceResponse r = result.get(0);
            assertThat(r.getId()).isEqualTo(1L);
            assertThat(r.getJobId()).isEqualTo(10L);
            assertThat(r.getJobCode()).isEqualTo("BOARD_CUTTING");
            assertThat(r.getJobName()).isEqualTo("JOB.BOARD_CUTTING");
            assertThat(r.getJobCategory()).isEqualTo("CUTTING");
            assertThat(r.getVariantCode()).isEqualTo("NORMAL_LESS_THAN_20");
            assertThat(r.getUnit()).isEqualTo("m");
            assertThat(r.getThicknessThresholdMm()).isEqualTo(20);
            assertThat(r.getPricePerUnit()).isEqualByComparingTo("12.50");
            assertThat(r.isPriceConfigured()).isTrue();
            assertThat(r.isJobActive()).isTrue();
            assertThat(r.isVariantActive()).isTrue();
            assertThat(r.getPriceEntryId()).isEqualTo(100L);
        }

        @Test
        @DisplayName("returns empty list when no variants exist")
        void returnsEmptyList() {
            when(jobVariantRepository.findAllWithJob()).thenReturn(List.of());
            when(priceCatalogService.findPricesBatch(anyList())).thenReturn(Map.of());

            List<JobPriceResponse> result = service.listAll();

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("handles missing price entry gracefully — pricePerUnit=null, unit falls back to entity")
        void handlesMissingPriceEntry() {
            when(jobVariantRepository.findAllWithJob()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList())).thenReturn(Map.of());

            List<JobPriceResponse> result = service.listAll();

            assertThat(result).hasSize(1);
            assertThat(result.get(0)).extracting(
                            JobPriceResponse::getPricePerUnit,
                            JobPriceResponse::getUnit,
                            JobPriceResponse::isPriceConfigured)
                    .containsExactly(null, "m", false);
        }

        @Test
        @DisplayName("reflects job inactive flag in response")
        void reflectsJobInactive() {
            job.setIsActive(false);
            when(jobVariantRepository.findAllWithJob()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            JobPriceResponse r = service.listAll().get(0);

            assertThat(r.isJobActive()).isFalse();
        }

        @Test
        @DisplayName("reflects variant inactive flag in response")
        void reflectsVariantInactive() {
            variant.setIsActive(false);
            when(jobVariantRepository.findAllWithJob()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            JobPriceResponse r = service.listAll().get(0);

            assertThat(r.isVariantActive()).isFalse();
        }

        @Test
        @DisplayName("passes distinct priceEntryIds to batch lookup")
        void passesBatchPriceIds() {
            JobVariantEntity variant2 = new JobVariantEntity();
            variant2.setId(2L);
            variant2.setJob(job);
            variant2.setVariantCode("NORMAL_OVER_20");
            variant2.setUnit("m");
            variant2.setPriceEntryId(100L); // same price entry
            variant2.setIsActive(true);

            when(jobVariantRepository.findAllWithJob()).thenReturn(List.of(variant, variant2));
            when(priceCatalogService.findPricesBatch(List.of(100L)))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            List<JobPriceResponse> result = service.listAll();

            assertThat(result).hasSize(2);
            verify(priceCatalogService).findPricesBatch(List.of(100L));
        }

        @Test
        @DisplayName("variant without thicknessThresholdMm — field is null in response")
        void nullThicknessThreshold() {
            variant.setThicknessThresholdMm(null);
            when(jobVariantRepository.findAllWithJob()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            JobPriceResponse r = service.listAll().get(0);

            assertThat(r.getThicknessThresholdMm()).isNull();
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("updates price and returns updated response")
        void updatesPrice() {
            BigDecimal newPrice = new BigDecimal("15.00");
            PriceEntryEntity updatedEntry = PriceEntryEntity.builder()
                    .id(100L).unit("m").currentPrice(newPrice).build();

            when(jobVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(100L, newPrice)).thenReturn(updatedEntry);

            JobPriceResponse result = service.update(1L,
                    UpdateComponentPriceRequest.builder().pricePerUnit(newPrice).build());

            assertThat(result.getPricePerUnit()).isEqualByComparingTo("15.00");
            assertThat(result.isPriceConfigured()).isTrue();
            assertThat(result.getJobCode()).isEqualTo("BOARD_CUTTING");
            assertThat(result.getVariantCode()).isEqualTo("NORMAL_LESS_THAN_20");
            verify(priceCatalogService).updatePrice(100L, newPrice);
        }

        @Test
        @DisplayName("throws IllegalArgumentException when variant not found")
        void throwsWhenNotFound() {
            when(jobVariantRepository.findById(anyLong())).thenReturn(Optional.empty());

            UpdateComponentPriceRequest request = UpdateComponentPriceRequest.builder()
                    .pricePerUnit(new BigDecimal("5.00"))
                    .build();

            BaseNotFoundException exception = assertThrows(BaseNotFoundException.class,
                    () -> service.update(99L, request));

            assertEquals("ex.job.variant.not.found", exception.getCode());
            assertEquals("Job variant not found: 99", exception.getLogMessage());
        }

        @Test
        @DisplayName("delegates to priceCatalogService with correct priceEntryId and price")
        void delegatesToCatalogService() {
            BigDecimal newPrice = new BigDecimal("18.00");
            PriceEntryEntity updatedEntry = PriceEntryEntity.builder()
                    .id(100L).unit("m").currentPrice(newPrice).build();

            when(jobVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(100L, newPrice)).thenReturn(updatedEntry);

            service.update(1L, UpdateComponentPriceRequest.builder().pricePerUnit(newPrice).build());

            verify(priceCatalogService).updatePrice(100L, newPrice);
        }
    }
}
