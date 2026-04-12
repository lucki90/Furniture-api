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
 * Service responsible for assigning price information to boards.
 */
@Slf4j
@Service
public class BoardPricingService {

    private static final BigDecimal MILLION = BigDecimal.valueOf(1_000_000);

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

        log.debug("Assigned prices to {} boards. Unique price keys: {}.", boardSet.size(), cache.size());
    }

    private void assignPriceToBoard(
            BoardDto board,
            PriceCatalogFacade priceCatalogFacade,
            Map<BoardPriceKey, PriceEntryDto> cache) {
        try {
            BoardPriceKey priceKey = BoardPriceKey.from(board);

            PriceEntryDto priceEntry = cache.computeIfAbsent(
                    priceKey,
                    key -> priceCatalogFacade.getPrice(key).orElse(PriceEntryDto.empty()));

            board.setPriceEntry(priceEntry);

            if (priceEntry.hasPrice()) {
                board.setTotalPrice(calculateTotalPrice(board, priceEntry));
            }
        } catch (IllegalArgumentException | NoSuchElementException ex) {
            log.warn("Failed to assign price to board '{}': {}", board.getBoardName(), ex.getMessage());
            ensurePriceEntryNotNull(board);
        } catch (NullPointerException ex) {
            log.warn("Missing board pricing data for '{}': {}", board.getBoardName(), ex.getMessage());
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
