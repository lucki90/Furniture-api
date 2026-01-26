package pl.lucki.furniture_api.infrastructure.service.pricing.catalog;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.key.JobPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryId;

/**
 * Main facade for price catalog operations. Provides type-safe methods for price lookups.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceCatalogFacade {

  private final PriceCatalogService priceCatalogService;

  // ==================== Type-safe getters ====================

  /**
   * Gets price for a board.
   */
  public Optional<PriceEntryDto> getPrice(BoardPriceKey key) {
    return priceCatalogService.findPrice(key.toCategory(), key.toVariantKey());
  }

  /**
   * Gets price for a component.
   */
  public Optional<PriceEntryDto> getPrice(ComponentPriceKey key) {
    return priceCatalogService.findPrice(key.toCategory(), key.toVariantKey());
  }

  /**
   * Gets price for a job.
   */
  public Optional<PriceEntryDto> getPrice(JobPriceKey key) {
    return priceCatalogService.findPrice(key.toCategory(), key.toVariantKey());
  }

  // ==================== Batch operations ====================

  /**
   * Batch lookup for board prices.
   */
  public Map<BoardPriceKey, PriceEntryDto> getPrices(Set<BoardPriceKey> keys) {
    if (keys.isEmpty()) {
      return Map.of();
    }

    Set<PriceEntryId> ids = keys.stream()
        .map(k -> new PriceEntryId(k.toCategory(), k.toVariantKey()))
        .collect(Collectors.toSet());

    Map<String, PriceEntryDto> resultMap = priceCatalogService.findPricesBatch(ids);

    Map<BoardPriceKey, PriceEntryDto> priceMap = new HashMap<>();
    for (BoardPriceKey key : keys) {
      String lookupKey = key.toCategory() + ":" + key.toVariantKey();
      PriceEntryDto price = resultMap.get(lookupKey);
      if (price != null) {
        priceMap.put(key, price);
      }
    }
    return priceMap;
  }

  /**
   * Batch lookup for component prices.
   */
  public Map<ComponentPriceKey, PriceEntryDto> getComponentPrices(Set<ComponentPriceKey> keys) {
    if (keys.isEmpty()) {
      return Map.of();
    }

    Set<PriceEntryId> ids = keys.stream()
        .map(k -> new PriceEntryId(k.toCategory(), k.toVariantKey()))
        .collect(Collectors.toSet());

    Map<String, PriceEntryDto> resultMap = priceCatalogService.findPricesBatch(ids);

    Map<ComponentPriceKey, PriceEntryDto> priceMap = new HashMap<>();
    for (ComponentPriceKey key : keys) {
      String lookupKey = key.toCategory() + ":" + key.toVariantKey();
      PriceEntryDto price = resultMap.get(lookupKey);
      if (price != null) {
        priceMap.put(key, price);
      }
    }
    return priceMap;
  }

  /**
   * Batch lookup for job prices.
   */
  public Map<JobPriceKey, PriceEntryDto> getJobPrices(Set<JobPriceKey> keys) {
    if (keys.isEmpty()) {
      return Map.of();
    }

    Set<PriceEntryId> ids = keys.stream()
        .map(k -> new PriceEntryId(k.toCategory(), k.toVariantKey()))
        .collect(Collectors.toSet());

    Map<String, PriceEntryDto> resultMap = priceCatalogService.findPricesBatch(ids);

    Map<JobPriceKey, PriceEntryDto> priceMap = new HashMap<>();
    for (JobPriceKey key : keys) {
      String lookupKey = key.toCategory() + ":" + key.toVariantKey();
      PriceEntryDto price = resultMap.get(lookupKey);
      if (price != null) {
        priceMap.put(key, price);
      }
    }
    return priceMap;
  }

  // ==================== Generic lookups ====================

  /**
   * Generic price lookup by category and variant key strings. Use when type-safe keys are not applicable.
   */
  public Optional<PriceEntryDto> findPrice(String category, String variantKey) {
    return priceCatalogService.findPrice(category, variantKey);
  }

  /**
   * Fallback lookup by variant key only (used when category is unknown). Searches across all categories for a matching
   * variant key.
   */
  public Optional<PriceEntryDto> getPriceByVariantKey(String variantKey) {
    return priceCatalogService.findByVariantKey(variantKey);
  }

  // ==================== Legacy compatibility ====================

  /**
   * Legacy method for backward compatibility. Use type-safe methods instead.
   *
   * @deprecated Use getPrice(BoardPriceKey), getPrice(ComponentPriceKey), or getPrice(JobPriceKey) instead.
   */
  @Deprecated
  public PriceEntryDto getScrapedElementById(String category, String variantKey) {
    return priceCatalogService.getPrice(category, variantKey);
  }
}
