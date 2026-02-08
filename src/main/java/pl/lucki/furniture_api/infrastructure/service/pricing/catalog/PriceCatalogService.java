package pl.lucki.furniture_api.infrastructure.service.pricing.catalog;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.repository.PriceEntryRepository;

/**
 * Service for price catalog CRUD operations. Uses ID-based price entries.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceCatalogService {

  private final PriceEntryRepository priceEntryRepository;

  /**
   * Finds a price entry by ID.
   */
  public Optional<PriceEntryDto> findById(Long id) {
    return priceEntryRepository.findById(id)
        .map(PriceEntryDto::fromEntity);
  }

  /**
   * Gets a price entry by ID or returns empty DTO if not found.
   */
  public PriceEntryDto getById(Long id) {
    return findById(id).orElse(PriceEntryDto.empty());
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
   * Batch lookup for prices by IDs - returns map keyed by price entry ID.
   */
  public Map<Long, PriceEntryDto> findPricesBatch(List<Long> ids) {
    if (ids.isEmpty()) {
      return Map.of();
    }

    List<PriceEntryEntity> entities = priceEntryRepository.findActiveByIds(ids);

    return entities.stream()
        .collect(Collectors.toMap(
            PriceEntryEntity::getId,
            PriceEntryDto::fromEntity
        ));
  }

  /**
   * Updates the price of an existing entry.
   */
  @Transactional
  public PriceEntryEntity updatePrice(Long id, BigDecimal newPrice) {
    PriceEntryEntity entity = priceEntryRepository.findById(id)
        .orElseThrow(() -> new PriceEntryNotFoundException("Price entry not found: " + id));

    entity.setCurrentPrice(newPrice);
    return priceEntryRepository.save(entity);
  }

  /**
   * Gets entity for updating.
   */
  public Optional<PriceEntryEntity> findEntity(Long id) {
    return priceEntryRepository.findById(id);
  }

  /**
   * Saves entity.
   */
  @Transactional
  public PriceEntryEntity save(PriceEntryEntity entity) {
    return priceEntryRepository.save(entity);
  }

  /**
   * Gets all entries.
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
