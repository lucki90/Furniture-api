package pl.lucki.furniture_api.infrastructure.service.pricing.catalog;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryId;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.repository.PriceEntryRepository;

/**
 * Service for price catalog CRUD operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceCatalogService {

  private final PriceEntryRepository priceEntryRepository;

  /**
   * Finds a price entry by category and variant key.
   */
  //TODO czy tutaj nie powinno byc @Transactional(readOnly = true) ?
  public Optional<PriceEntryDto> findPrice(String category, String variantKey) {
    return priceEntryRepository.findByKey(category, variantKey)
        .map(PriceEntryDto::fromEntity);
  }

  /**
   * Gets a price entry or returns empty DTO if not found.
   */
  public PriceEntryDto getPrice(String category, String variantKey) {
    return findPrice(category, variantKey).orElse(PriceEntryDto.empty());
  }

  /**
   * Finds all prices for a given category.
   */
  public List<PriceEntryDto> findByCategory(String category) {
    return priceEntryRepository.findByCategory(category).stream()
        .map(PriceEntryDto::fromEntity)
        .toList();
  }

  /**
   * Gets all active price entries.
   */
  public List<PriceEntryDto> findAllActive() {
    return priceEntryRepository.findAllActive().stream()
        .map(PriceEntryDto::fromEntity)
        .toList();
  }

  /**
   * Finds a price entry by variant key only (fallback when category is unknown). Returns first match if multiple
   * entries exist with same variant key.
   */
  public Optional<PriceEntryDto> findByVariantKey(String variantKey) {
    return priceEntryRepository.findByVariantKey(variantKey)
        .map(PriceEntryDto::fromEntity);
  }

  /**
   * Batch lookup for prices - returns map keyed by category:variantKey.
   */
  public Map<String, PriceEntryDto> findPricesBatch(Set<PriceEntryId> keys) {
    if (keys.isEmpty()) {
      return Map.of();
    }

    List<PriceEntryEntity> entities = priceEntryRepository.findAllById(keys);

    return entities.stream()
        .collect(Collectors.toMap(
            e -> e.getCategory() + ":" + e.getVariantKey(),
            PriceEntryDto::fromEntity
        ));
  }

  /**
   * Updates the price of an existing entry.
   */
  @Transactional
  public PriceEntryEntity updatePrice(String category, String variantKey, java.math.BigDecimal newPrice) {
    PriceEntryId id = new PriceEntryId(category, variantKey);
    PriceEntryEntity entity = priceEntryRepository.findById(id)
        .orElseThrow(() -> new PriceEntryNotFoundException("Price entry not found: " + id));

    entity.setPrice(newPrice);
    return priceEntryRepository.save(entity);
  }

  /**
   * Gets entity for updating (used by scraping).
   */
  public Optional<PriceEntryEntity> findEntity(String category, String variantKey) {
    return priceEntryRepository.findByKey(category, variantKey);
  }

  /**
   * Saves entity (used by scraping).
   */
  @Transactional
  public PriceEntryEntity save(PriceEntryEntity entity) {
    return priceEntryRepository.save(entity);
  }

  /**
   * Gets all entries (for scraping iteration).
   */
  public List<PriceEntryDto> findAll() {
    return priceEntryRepository.findAll().stream()
        .map(PriceEntryDto::fromEntity)
        .toList();
  }

  /**
   * Exception for missing price entries.
   */
  public static class PriceEntryNotFoundException extends RuntimeException {

    public PriceEntryNotFoundException(String message) {
      super(message);
    }
  }
}
