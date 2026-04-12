package pl.lucki.furniture_api.infrastructure.service.pricing.history;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.history.PriceHistoryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.pricing.history.PriceHistoryRepository;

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
                .priceEntryId(priceEntry.getId())
                .price(priceEntry.getCurrentPrice())
                .source(source)
                .recordedAt(LocalDateTime.now())
                .build();

        PriceHistoryEntity saved = priceHistoryRepository.save(historyEntry);
        log.debug("Recorded price history|priceEntryId={}|price={}|source={}",
                priceEntry.getId(), priceEntry.getCurrentPrice(), source);
        return saved;
    }

    /**
     * Records a price change from scraping.
     */
    @Transactional
    public PriceHistoryEntity recordScrapingResult(Long priceEntryId, BigDecimal price) {
        PriceHistoryEntity historyEntry = PriceHistoryEntity.builder()
                .priceEntryId(priceEntryId)
                .price(price)
                .source(SOURCE_SCRAPING)
                .recordedAt(LocalDateTime.now())
                .build();

        return priceHistoryRepository.save(historyEntry);
    }

    /**
     * Gets price history for an entry.
     */
    public List<PriceHistoryEntity> getHistory(Long priceEntryId) {
        return priceHistoryRepository.findByPriceEntryId(priceEntryId);
    }

    /**
     * Gets the latest recorded price for an entry.
     */
    public Optional<PriceHistoryEntity> getLatest(Long priceEntryId) {
        return priceHistoryRepository.findFirstByPriceEntryIdOrderByRecordedAtDesc(priceEntryId);
    }

    /**
     * Gets price history for an entry within a date range. Results are sorted chronologically (oldest first) for
     * charts.
     *
     * @param priceEntryId ID pozycji cenowej
     * @param from         data początkowa (włącznie)
     * @param to           data końcowa (włącznie)
     * @return lista historii cen posortowana chronologicznie
     */
    public List<PriceHistoryEntity> getHistoryInDateRange(Long priceEntryId, LocalDateTime from, LocalDateTime to) {
        log.debug("Getting price history|priceEntryId={}|from={}|to={}", priceEntryId, from, to);
        return priceHistoryRepository.findByPriceEntryIdAndDateRange(priceEntryId, from, to);
    }
}
