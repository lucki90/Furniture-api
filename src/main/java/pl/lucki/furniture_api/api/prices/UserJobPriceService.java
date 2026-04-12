package pl.lucki.furniture_api.api.prices;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateComponentPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.response.JobPriceResponse;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobVariantRepository;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;

/**
 * User-facing service for viewing and updating job variant prices.
 * <p>
 * Job variants (cutting, milling, edge-banding etc.) are defined and managed by the admin panel. This service allows
 * users to view all job prices and update them on existing variants.
 * </p>
 * User identity resolved from SecurityContext via CurrentUserProvider (when per-user isolation is needed).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserJobPriceService {

    private final JobVariantRepository jobVariantRepository;
    private final PriceCatalogService priceCatalogService;

    /**
     * Returns all job variants, sorted by category → job code → variant code.
     */
    public List<JobPriceResponse> listAll() {
        List<JobVariantEntity> variants = jobVariantRepository.findAllWithJob();

        List<Long> priceIds = variants.stream()
                .map(JobVariantEntity::getPriceEntryId)
                .distinct()
                .toList();
        Map<Long, PriceEntryDto> priceMap = priceCatalogService.findPricesBatch(priceIds);

        return variants.stream()
                .map(v -> toResponse(v, priceMap))
                .toList();
    }

    /**
     * Updates the price of an existing job variant.
     *
     * @param variantId the job variant ID
     * @param request   new price (reuses UpdateComponentPriceRequest — same structure)
     * @return updated response
     */
    @Transactional
    public JobPriceResponse update(Long variantId, UpdateComponentPriceRequest request) {
        JobVariantEntity entity = jobVariantRepository.findById(variantId)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.job.variant.not.found",
                        "Job variant not found: " + variantId));

        PriceEntryEntity updatedPrice = priceCatalogService.updatePrice(
                entity.getPriceEntryId(), request.getPricePerUnit());

        log.info("Updated job price|variantId={}|job={}|variant={}|newPrice={}",
                variantId, entity.getJob().getCode(), entity.getVariantCode(), request.getPricePerUnit());

        return toResponse(entity, Map.of(updatedPrice.getId(), PriceEntryDto.fromEntity(updatedPrice)));
    }

    // ── private helpers ──────────────────────────────────────────────────────

    private JobPriceResponse toResponse(JobVariantEntity entity, Map<Long, PriceEntryDto> priceMap) {
        PriceEntryDto price = priceMap.get(entity.getPriceEntryId());
        BigDecimal priceValue = price != null ? price.getPrice() : null;
        String unit = price != null ? price.getUnit() : entity.getUnit();

        return JobPriceResponse.builder()
                .id(entity.getId())
                .jobId(entity.getJob().getId())
                .jobCode(entity.getJob().getCode())
                .jobName(entity.getJob().getTranslationKey())
                .jobCategory(entity.getJob().getCategory())
                .variantCode(entity.getVariantCode())
                .unit(unit)
                .thicknessThresholdMm(entity.getThicknessThresholdMm())
                .pricePerUnit(priceValue)
                .priceConfigured(price != null && price.hasPrice())
                .jobActive(Boolean.TRUE.equals(entity.getJob().getIsActive()))
                .variantActive(Boolean.TRUE.equals(entity.getIsActive()))
                .priceEntryId(entity.getPriceEntryId())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
