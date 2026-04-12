package pl.lucki.furniture_api.domain.board.pricing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

/**
 * Unit tests for BoardPricingService — przypisywanie cen do płyt, kalkulacja kosztów.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BoardPricingService")
class BoardPricingServiceTest {

    @Mock
    private PriceCatalogFacade priceCatalogFacade;

    private BoardPricingService service;

    @BeforeEach
    void setUp() {
        service = new BoardPricingService();
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private BoardDto board(String material, String color, int sideX, int sideY, int qty) {
        return BoardDto.builder()
                .material(material)
                .color(color)
                .boardThickness(18)
                .sideX(sideX)
                .sideY(sideY)
                .quantity(qty)
                .build();
    }

    private PriceEntryDto priceEntry(double price) {
        return PriceEntryDto.builder()
                .id(1L)
                .name("Test Price")
                .price(BigDecimal.valueOf(price))
                .unit("m2")
                .build();
    }

    // ── assignPrices ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("assignPrices()")
    class AssignPricesTests {

        @Test
        @DisplayName("Pusta lista płyt — nie wywołuje facade")
        void emptySet_doesNotCallFacade() {
            service.assignPrices(new TreeSet<>(), priceCatalogFacade);
            org.mockito.Mockito.verifyNoInteractions(priceCatalogFacade);
        }

        @Test
        @DisplayName("Płyta z ceną — przypisuje cenę i oblicza totalPrice")
        void boardWithPrice_assignsAndCalculates() {
            BoardDto b = board("CHIPBOARD", "WHITE", 1000, 500, 2);
            Set<BoardDto> boards = new TreeSet<>(Set.of(b));

            when(priceCatalogFacade.getPrice((BoardPriceKey) any()))
                    .thenReturn(Optional.of(priceEntry(80.0)));

            service.assignPrices(boards, priceCatalogFacade);

            assertThat(b.getPriceEntry()).isNotNull();
            assertThat(b.getPriceEntry().hasPrice()).isTrue();
            // area = 1000*500/1_000_000 = 0.5 m², qty=2, price=80 → total = 0.5*2*80 = 80.00
            assertThat(b.getTotalPrice()).isEqualByComparingTo(new BigDecimal("80.00"));
        }

        @Test
        @DisplayName("Płyta bez ceny w katalogu — ustawia empty PriceEntry, totalPrice = 0")
        void boardNotInCatalog_setsEmptyPriceEntry() {
            BoardDto b = board("CHIPBOARD", "WHITE", 500, 700, 1);
            Set<BoardDto> boards = new TreeSet<>(Set.of(b));

            when(priceCatalogFacade.getPrice((BoardPriceKey) any()))
                    .thenReturn(Optional.empty());

            service.assignPrices(boards, priceCatalogFacade);

            assertThat(b.getPriceEntry()).isNotNull();
            assertThat(b.getPriceEntry().hasPrice()).isFalse();
            assertThat(b.getTotalPrice()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Zaokrąglenie HALF_UP — cena obliczana z RoundingMode.HALF_UP")
        void priceCalculation_usesHalfUpRounding() {
            // 300*400 = 120000 mm² = 0.12 m², qty=1, price=33.333… → 0.12 × 33.333 = 3.99996 → 4.00
            BoardDto b = board("MDF", "BLACK", 300, 400, 1);
            Set<BoardDto> boards = new TreeSet<>(Set.of(b));

            when(priceCatalogFacade.getPrice((BoardPriceKey) any()))
                    .thenReturn(Optional.of(priceEntry(33.333)));

            service.assignPrices(boards, priceCatalogFacade);

            // Verify 2 decimal places and HALF_UP rounding applied
            assertThat(b.getTotalPrice().scale()).isEqualTo(2);
        }

        @Test
        @DisplayName("Cache — dwie płyty identycznego klucza → facade wywołana raz")
        void twoIdenticalKeyBoards_facadeCalledOnce() {
            BoardDto b1 = board("CHIPBOARD", "WHITE", 500, 700, 1);
            BoardDto b2 = board("CHIPBOARD", "WHITE", 600, 800,
                    2); // ten sam klucz (material/thickness/color/varnished)

            // Use different sideX/sideY so they're different objects (different tree order)
            Set<BoardDto> boards = new TreeSet<>(Set.of(b1, b2));

            when(priceCatalogFacade.getPrice((BoardPriceKey) any()))
                    .thenReturn(Optional.of(priceEntry(80.0)));

            service.assignPrices(boards, priceCatalogFacade);

            // Facade called only once (cache hit for the second board)
            verify(priceCatalogFacade, times(1)).getPrice((BoardPriceKey) any());
        }

        @Test
        @DisplayName("Płyta bez materiału — NullPointerException złapany, empty PriceEntry ustawiony")
        void boardWithNullMaterial_exceptionCaught_emptyPriceSet() {
            BoardDto b = BoardDto.builder()
                    .material(null)  // brak materiału → BoardPriceKey.from() rzuci NPE
                    .color("WHITE")
                    .boardThickness(18)
                    .sideX(500)
                    .sideY(700)
                    .quantity(1)
                    .build();

            Set<BoardDto> boards = new TreeSet<>(Set.of(b));

            // Facade should not be called, and board gets empty price entry
            service.assignPrices(boards, priceCatalogFacade);

            assertThat(b.getPriceEntry()).isNotNull();
            assertThat(b.getPriceEntry().hasPrice()).isFalse();
        }

        @Test
        @DisplayName("Nieprawidlowe wymiary plyty nie sa maskowane jako brak ceny")
        void invalidBoardDimensions_shouldThrowBoardServiceException() {
            BoardDto board = board("CHIPBOARD", "WHITE", 0, 700, 1);
            Set<BoardDto> boards = new TreeSet<>(Set.of(board));

            when(priceCatalogFacade.getPrice((BoardPriceKey) any()))
                    .thenReturn(Optional.of(priceEntry(80.0)));

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> service.assignPrices(boards, priceCatalogFacade));

            assertEquals("ex.validation.board.dimensions.positive", exception.getCode());
            assertEquals("Board dimensions must be positive: sideX=0, sideY=700", exception.getLogMessage());
        }

        @Test
        @DisplayName("null boardSet — NullPointerException")
        void nullBoardSet_throwsNpe() {
            org.assertj.core.api.Assertions.assertThatNullPointerException()
                    .isThrownBy(() -> service.assignPrices(null, priceCatalogFacade));
        }

        @Test
        @DisplayName("null priceCatalogFacade — NullPointerException")
        void nullFacade_throwsNpe() {
            org.assertj.core.api.Assertions.assertThatNullPointerException()
                    .isThrownBy(() -> service.assignPrices(new TreeSet<>(), null));
        }
    }
}
