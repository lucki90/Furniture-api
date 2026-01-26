package pl.lucki.furniture_api.infrastructure.service.pricing.scraping;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.PriceHistoryService;

/**
 * Facade for price scraping operations. Orchestrates web scraping, price updates, and history recording.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceScrapingFacade {

  private final PriceCatalogService priceCatalogService;
  private final WebScrapingService webScrapingService;
  private final PriceHistoryService priceHistoryService;

  /**
   * Updates all prices that have scraping URLs configured.
   */
  public ScrapingResult updateAllPrices() {
    List<PriceEntryDto> entries = priceCatalogService.findAll();
    int successCount = 0;
    int failCount = 0;
    int skippedCount = 0;

    for (PriceEntryDto dto : entries) {
      if (dto.getSourceUrl() == null || dto.getSourceUrl().isBlank()) {
        skippedCount++;
        continue;
      }

      try {
        Optional<BigDecimal> newPrice = webScrapingService.tryScrapePrice(
            dto.getSourceUrl(),
            dto.getUrlSelector()
        );

        if (newPrice.isPresent()) {
          updatePriceAndRecordHistory(dto.getCategory(), dto.getVariantKey(), newPrice.get());
          successCount++;
          log.debug("Updated price|category={}|variantKey={}|price={}",
              dto.getCategory(), dto.getVariantKey(), newPrice.get());
        } else {
          failCount++;
          log.warn("Could not scrape price|category={}|variantKey={}",
              dto.getCategory(), dto.getVariantKey());
        }
      } catch (Exception e) {
        failCount++;
        log.error("Failed to update price|category={}|variantKey={}|url={}",
            dto.getCategory(), dto.getVariantKey(), dto.getSourceUrl(), e);
      }
    }

    log.info("Scraping completed|total={}|success={}|failed={}|skipped={}",
        entries.size(), successCount, failCount, skippedCount);

    return new ScrapingResult(entries.size(), successCount, failCount, skippedCount);
  }

  /**
   * Updates a single price entry.
   */
  public boolean updatePrice(String category, String variantKey) {
    Optional<PriceEntryDto> entry = priceCatalogService.findPrice(category, variantKey);

    if (entry.isEmpty()) {
      log.warn("Price entry not found|category={}|variantKey={}", category, variantKey);
      return false;
    }

    PriceEntryDto dto = entry.get();
    if (dto.getSourceUrl() == null || dto.getSourceUrl().isBlank()) {
      log.warn("No source URL configured|category={}|variantKey={}", category, variantKey);
      return false;
    }

    Optional<BigDecimal> newPrice = webScrapingService.tryScrapePrice(
        dto.getSourceUrl(),
        dto.getUrlSelector()
    );

    if (newPrice.isPresent()) {
      updatePriceAndRecordHistory(category, variantKey, newPrice.get());
      return true;
    }

    return false;
  }

  private void updatePriceAndRecordHistory(String category, String variantKey, BigDecimal newPrice) {
    PriceEntryEntity updated = priceCatalogService.updatePrice(category, variantKey, newPrice);
    priceHistoryService.recordPriceChange(updated, PriceHistoryService.SOURCE_SCRAPING);
  }

  /**
   * Result of a scraping run.
   */
  public record ScrapingResult(int total, int success, int failed, int skipped) {

  }
}
