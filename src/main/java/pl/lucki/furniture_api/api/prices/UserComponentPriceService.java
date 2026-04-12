package pl.lucki.furniture_api.api.prices;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateComponentPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.response.ComponentPriceResponse;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentVariantRepository;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;

/**
 * User-facing service for viewing and updating component variant prices.
 * <p>
 * Unlike board prices (where users can create their own variants), component variants are managed by the admin panel.
 * This service allows users to view all active component prices and update prices on existing variants.
 * </p>
 * User identity resolved from SecurityContext via CurrentUserProvider (when per-user isolation is needed).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserComponentPriceService {

    private final ComponentVariantRepository componentVariantRepository;
    private final PriceCatalogService priceCatalogService;

    /**
     * Returns all component variants visible to the user, sorted by category → component code → model code.
     */
    public List<ComponentPriceResponse> listAll() {
        List<ComponentVariantEntity> variants = componentVariantRepository.findAllWithComponent();

        List<Long> priceIds = variants.stream()
                .map(ComponentVariantEntity::getPriceEntryId)
                .distinct()
                .toList();
        Map<Long, PriceEntryDto> priceMap = priceCatalogService.findPricesBatch(priceIds);

        return variants.stream()
                .map(v -> toResponse(v, priceMap))
                .toList();
    }

    /**
     * Updates the price of an existing component variant.
     *
     * @param variantId the component variant ID
     * @param request   new price
     * @return updated response
     */
    @Transactional
    public ComponentPriceResponse update(Long variantId, UpdateComponentPriceRequest request) {
        ComponentVariantEntity entity = componentVariantRepository.findById(variantId)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.component.variant.not.found",
                        "Component variant not found: " + variantId));

        PriceEntryEntity updatedPrice = priceCatalogService.updatePrice(
                entity.getPriceEntryId(), request.getPricePerUnit());

        log.info("Updated component price|variantId={}|component={}|model={}|newPrice={}",
                variantId, entity.getComponent().getCode(), entity.getModelCode(), request.getPricePerUnit());

        return toResponse(entity, Map.of(updatedPrice.getId(), PriceEntryDto.fromEntity(updatedPrice)));
    }

    // ── private helpers ──────────────────────────────────────────────────────

    private ComponentPriceResponse toResponse(ComponentVariantEntity entity,
            Map<Long, PriceEntryDto> priceMap) {
        PriceEntryDto price = priceMap.get(entity.getPriceEntryId());
        BigDecimal priceValue = price != null ? price.getPrice() : null;
        String unit = price != null ? price.getUnit() : null;

        return ComponentPriceResponse.builder()
                .id(entity.getId())
                .componentId(entity.getComponent().getId())
                .componentCode(entity.getComponent().getCode())
                .componentName(entity.getComponent().getTranslationKey())
                .category(entity.getComponent().getCategory())
                .modelCode(entity.getModelCode())
                .additionalInfo(entity.getAdditionalInfo())
                .unit(unit)
                .pricePerUnit(priceValue)
                .priceConfigured(price != null && price.hasPrice())
                .componentActive(Boolean.TRUE.equals(entity.getComponent().getIsActive()))
                .variantActive(Boolean.TRUE.equals(entity.getIsActive()))
                .priceEntryId(entity.getPriceEntryId())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
