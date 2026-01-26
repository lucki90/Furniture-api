package pl.lucki.furniture_api.infrastructure.service.pricing.history;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.model.PriceHistoryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.repository.PriceHistoryRepository;

/**
 * Service for managing price history records.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceHistoryService {

  private final PriceHistoryRepository priceHistoryRepository;

  public static final String SOURCE_MANUAL = "MANUAL";
  public static final String SOURCE_SCRAPING = "SCRAPING";
  public static final String SOURCE_IMPORT = "IMPORT";

  /**
   * Records a price change in history.
   */
  @Transactional
  public PriceHistoryEntity recordPriceChange(PriceEntryEntity priceEntry, String source) {
    PriceHistoryEntity historyEntry = PriceHistoryEntity.builder()
        .category(priceEntry.getCategory())
        .variantKey(priceEntry.getVariantKey())
        .price(priceEntry.getPrice())
        .source(source)
        .recordedAt(LocalDateTime.now())
        .build();

    PriceHistoryEntity saved = priceHistoryRepository.save(historyEntry);
    log.debug("Recorded price history|category={}|variantKey={}|price={}|source={}",
        priceEntry.getCategory(), priceEntry.getVariantKey(), priceEntry.getPrice(), source);
    return saved;
  }

  /**
   * Records a price change from scraping.
   */
  @Transactional
  public PriceHistoryEntity recordScrapingResult(String category, String variantKey, BigDecimal price) {
    PriceHistoryEntity historyEntry = PriceHistoryEntity.builder()
        .category(category)
        .variantKey(variantKey)
        .price(price)
        .source(SOURCE_SCRAPING)
        .recordedAt(LocalDateTime.now())
        .build();

    return priceHistoryRepository.save(historyEntry);
  }

  /**
   * Gets price history for an entry.
   */
  public List<PriceHistoryEntity> getHistory(String category, String variantKey) {
    return priceHistoryRepository.findByPriceEntry(category, variantKey);
  }

  /**
   * Gets the latest recorded price for an entry.
   */
  public PriceHistoryEntity getLatest(String category, String variantKey) {
    return priceHistoryRepository.findLatestByPriceEntry(category, variantKey);
  }
}
