package pl.lucki.furniture_api.infrastructure.service.pricing.catalog;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;
import pl.lucki.furniture_api.domain.pricing.key.JobPriceKey;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.BoardVariantRepository;

/**
 * Main facade for price catalog operations. Provides methods for price lookups by ID and convenience methods using
 * type-safe keys (BoardPriceKey, ComponentPriceKey, JobPriceKey).
 * <p>
 * Prices are accessed via price_entry_id from variant tables (board_variant, veneer_variant, component_variant,
 * job_variant).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceCatalogFacade {

    private static final Long SYSTEM_USER_ID = 1L;

    private final PriceCatalogService priceCatalogService;
    private final BoardVariantRepository boardVariantRepository;
    private final ComponentVariantRepository componentVariantRepository;
    private final JobVariantRepository jobVariantRepository;

    /**
     * Gets price entry by ID.
     */
    public Optional<PriceEntryDto> getPrice(Long priceEntryId) {
        return priceCatalogService.findById(priceEntryId);
    }

    /**
     * Gets an active price by exact catalog entry name.
     */
    public Optional<PriceEntryDto> getPriceByName(String name) {
        return priceCatalogService.findActiveByName(name);
    }

    /**
     * Gets price for a board based on material, thickness, color, and varnish status. Uses system user for lookups
     * (default prices). Looks up the board_variant table to find the price_entry_id.
     */
    public Optional<PriceEntryDto> getPrice(BoardPriceKey key) {
        return boardVariantRepository.findByMaterialCodeAndParams(
                        key.material(),
                        key.thickness(),
                        key.color(),
                        key.varnished(),
                        SYSTEM_USER_ID)
                .flatMap(variant -> priceCatalogService.findById(variant.getPriceEntryId()));
    }

    /**
     * Gets price for a board for a specific user. First checks user's own variants, then falls back to system
     * variants.
     */
    public Optional<PriceEntryDto> getPrice(BoardPriceKey key, Long userId) {
        // First try user's own variant
        if (userId != null && !userId.equals(SYSTEM_USER_ID)) {
            var userVariant = boardVariantRepository.findByMaterialCodeAndParams(
                    key.material(),
                    key.thickness(),
                    key.color(),
                    key.varnished(),
                    userId);
            if (userVariant.isPresent()) {
                return priceCatalogService.findById(userVariant.get().getPriceEntryId());
            }
        }
        // Fall back to system variant
        return getPrice(key);
    }

    /**
     * Gets price for a component based on category and model. Looks up the component_variant table to find the
     * price_entry_id.
     */
    public Optional<PriceEntryDto> getPrice(ComponentPriceKey key) {
        return componentVariantRepository.findByComponentCodeAndModelCode(
                        key.category().name(),
                        key.model())
                .flatMap(variant -> priceCatalogService.findById(variant.getPriceEntryId()));
    }

    /**
     * Gets price for a job based on category and type. Looks up the job_variant table to find the price_entry_id.
     */
    public Optional<PriceEntryDto> getPrice(JobPriceKey key) {
        return jobVariantRepository.findByJobCodeAndVariantCode(
                        key.category().name(),
                        key.type())
                .flatMap(variant -> priceCatalogService.findById(variant.getPriceEntryId()));
    }

    /**
     * Gets price entry by ID or returns empty DTO if not found.
     */
    public PriceEntryDto getPriceOrEmpty(Long priceEntryId) {
        return priceCatalogService.getById(priceEntryId);
    }

    /**
     * Batch lookup for prices by IDs.
     */
    public Map<Long, PriceEntryDto> getPrices(List<Long> priceEntryIds) {
        return priceCatalogService.findPricesBatch(priceEntryIds);
    }

    /**
     * Gets all active price entries.
     */
    public List<PriceEntryDto> getAllActive() {
        return priceCatalogService.findAllActive();
    }
}
