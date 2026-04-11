package pl.lucki.furniture_api.domain.board.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

/**
 * Service responsible for assigning price information to boards. Handles price lookups from the catalog and calculates
 * total prices based on board dimensions.
 */
@Slf4j
@Service
public class BoardPricingService {

    private static final BigDecimal MILLION = BigDecimal.valueOf(1_000_000); // mm^2 -> m^2

    /**
     * Assigns price information to all boards in the set. Uses caching to optimize repeated price lookups for identical
     * board types.
     *
     * @param boardSet           the set of boards to price
     * @param priceCatalogFacade the facade for price lookups
     */
    public void assignPrices(Set<BoardDto> boardSet, PriceCatalogFacade priceCatalogFacade) {
        Objects.requireNonNull(boardSet, "boardSet cannot be null");
        Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");

        if (boardSet.isEmpty()) {
            return;
        }

        Map<BoardPriceKey, PriceEntryDto> cache = new HashMap<>(Math.max(16, boardSet.size()));

        for (BoardDto board : boardSet) {
            assignPriceToBoard(board, priceCatalogFacade, cache);
        }

        log.debug("Przypisano ceny do {} płyt. Unikalnych kluczy cenowych: {}.", boardSet.size(), cache.size());
    }

    private void assignPriceToBoard(BoardDto board, PriceCatalogFacade priceCatalogFacade,
            Map<BoardPriceKey, PriceEntryDto> cache) {
        try {
            BoardPriceKey priceKey = BoardPriceKey.from(board);

            PriceEntryDto priceEntry = cache.computeIfAbsent(
                    priceKey, key -> priceCatalogFacade.getPrice(key).orElse(PriceEntryDto.empty())
            );

            board.setPriceEntry(priceEntry);

            if (priceEntry.hasPrice()) {
                BigDecimal totalPrice = calculateTotalPrice(board, priceEntry);
                board.setTotalPrice(totalPrice);
            }
        } catch (IllegalArgumentException | NoSuchElementException ex) {
            // Expected exceptions when price key cannot be created or price not found
            log.warn("Nie udało się przypisać ceny do płyty '{}': {}", board.getBoardName(), ex.getMessage());
            ensurePriceEntryNotNull(board);
        } catch (NullPointerException ex) {
            // Missing required data in board
            log.warn("Brakujące dane w płycie '{}': {}", board.getBoardName(), ex.getMessage());
            ensurePriceEntryNotNull(board);
        } catch (RuntimeException ex) {
            // Unexpected error - log with full stack trace but don't fail the whole operation
            log.error("Nieoczekiwany błąd przy przypisywaniu ceny do płyty '{}': {}",
                    board.getBoardName(), ex.getMessage(), ex);
            ensurePriceEntryNotNull(board);
        }
    }

    private BigDecimal calculateTotalPrice(BoardDto board, PriceEntryDto priceEntry) {
        BigDecimal areaM2 = computeAreaM2(board.getSideX(), board.getSideY());
        return areaM2
                .multiply(BigDecimal.valueOf(board.getQuantity()))
                .multiply(priceEntry.getPrice())
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal computeAreaM2(int sideXmm, int sideYmm) {
        if (sideXmm <= 0 || sideYmm <= 0) {
            throw new BoardServiceException(
                    "ex.validation.board.dimensions.positive",
                    String.format("Board dimensions must be positive: sideX=%d, sideY=%d", sideXmm, sideYmm),
                    Map.of("sideX", String.valueOf(sideXmm), "sideY", String.valueOf(sideYmm)));
        }
        return BigDecimal.valueOf((long) sideXmm * (long) sideYmm)
                .divide(MILLION, 4, RoundingMode.HALF_UP);
    }

    private void ensurePriceEntryNotNull(BoardDto board) {
        if (board.getPriceEntry() == null) {
            board.setPriceEntry(PriceEntryDto.empty());
        }
    }
}
