package pl.lucki.furniture_api.kitchen.domain.filler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.FillerPanelRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.FillerPanelResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Unit tests for FillerPanelCalculationService — kalkulacja blend (kosztów i komponentów).
 */
@DisplayName("FillerPanelCalculationService")
class FillerPanelCalculationServiceTest {

    private FillerPanelCalculationService service;

    @BeforeEach
    void setUp() {
        service = new FillerPanelCalculationService();
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private FillerPanelRequest.FillerPanelRequestBuilder validRequest() {
        return FillerPanelRequest.builder()
                .fillerType(FillerPanelType.SIDE_FILLER)
                .widthMm(50)
                .heightMm(720)
                .thicknessMm(18)
                .veneerShortEdges(1)
                .veneerLongEdges(0);
    }

    // ── validateRequest ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("Walidacja requestu")
    class ValidationTests {

        @Test
        @DisplayName("Szerokość poniżej 20mm — KitchenServiceValidationException")
        void widthBelowMin_throwsException() {
            FillerPanelRequest req = validRequest().widthMm(19).build();
            assertThatThrownBy(() -> service.calculateFillerPanel(req))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .extracting("code")
                    .isEqualTo("ex.validation.kitchen.filler.width.too.small");
        }

        @Test
        @DisplayName("Szerokość powyżej 300mm — KitchenServiceValidationException")
        void widthAboveMax_throwsException() {
            FillerPanelRequest req = validRequest().widthMm(301).build();
            assertThatThrownBy(() -> service.calculateFillerPanel(req))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .extracting("code")
                    .isEqualTo("ex.validation.kitchen.filler.width.too.large");
        }

        @Test
        @DisplayName("Szerokość = 20mm (granica minimalna) — brak wyjątku")
        void widthAtMin_noException() {
            FillerPanelRequest req = validRequest().widthMm(20).build();
            assertThat(service.calculateFillerPanel(req)).isNotNull();
        }

        @Test
        @DisplayName("Szerokość = 300mm (granica maksymalna) — brak wyjątku")
        void widthAtMax_noException() {
            FillerPanelRequest req = validRequest().widthMm(300).build();
            assertThat(service.calculateFillerPanel(req)).isNotNull();
        }
    }

    // ── calculateFillerPanel ─────────────────────────────────────────────────

    @Nested
    @DisplayName("calculateFillerPanel()")
    class CalculateFillerPanelTests {

        @Test
        @DisplayName("Wynik zawiera wszystkie wymagane pola")
        void result_containsAllFields() {
            FillerPanelRequest req = validRequest()
                    .materialCode("CHIPBOARD")
                    .colorCode("WHITE")
                    .leftSide(true)
                    .build();

            FillerPanelResponse resp = service.calculateFillerPanel(req);

            assertThat(resp.getFillerType()).isEqualTo(FillerPanelType.SIDE_FILLER);
            assertThat(resp.getWidthMm()).isEqualTo(50);
            assertThat(resp.getHeightMm()).isEqualTo(720);
            assertThat(resp.getMaterialCode()).isEqualTo("CHIPBOARD");
            assertThat(resp.getColorCode()).isEqualTo("WHITE");
            assertThat(resp.isLeftSide()).isTrue();
        }

        @Test
        @DisplayName("Koszt materiału: 50×720mm = 0.036 m² × 80 = 2.88 PLN")
        void materialCost_correct() {
            // area = 50 * 720 / 1_000_000 = 0.036 m²; pricePerM2 = 80.0 → 2.88
            FillerPanelRequest req = validRequest().widthMm(50).heightMm(720).build();
            FillerPanelResponse resp = service.calculateFillerPanel(req);
            assertThat(resp.getMaterialCost()).isEqualByComparingTo(new BigDecimal("2.88"));
        }

        @Test
        @DisplayName("Koszt cięcia: obwód 2×(50+720)=1540mm=1.54m × 2.0 = 3.08 PLN")
        void cuttingCost_correct() {
            FillerPanelRequest req = validRequest().widthMm(50).heightMm(720).build();
            FillerPanelResponse resp = service.calculateFillerPanel(req);
            // perimeter = 2*(50+720) = 1540mm = 1.54m; price = 2.0 → 3.08
            assertThat(resp.getCuttingCost()).isEqualByComparingTo(new BigDecimal("3.08"));
        }

        @Test
        @DisplayName("Koszt okleiny: 1 krótka krawędź (50mm) = 0.05m × 3.0 = 0.15 PLN")
        void veneerCost_oneShortEdge() {
            FillerPanelRequest req = validRequest()
                    .veneerShortEdges(1)
                    .veneerLongEdges(0)
                    .build();
            FillerPanelResponse resp = service.calculateFillerPanel(req);
            // veneer length = 1*50 = 50mm = 0.05m; price = 3.0 → 0.15
            assertThat(resp.getVeneerCost()).isEqualByComparingTo(new BigDecimal("0.15"));
        }

        @Test
        @DisplayName("Koszt okleiny: 0 krawędzi = 0.00 PLN")
        void veneerCost_noEdges_isZero() {
            FillerPanelRequest req = validRequest()
                    .veneerShortEdges(0)
                    .veneerLongEdges(0)
                    .build();
            FillerPanelResponse resp = service.calculateFillerPanel(req);
            assertThat(resp.getVeneerCost()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Koszt okleiny: 2 długie krawędzie = 2×720=1440mm=1.44m × 3.0 = 4.32 PLN")
        void veneerCost_twoLongEdges() {
            FillerPanelRequest req = validRequest()
                    .veneerShortEdges(0)
                    .veneerLongEdges(2)
                    .build();
            FillerPanelResponse resp = service.calculateFillerPanel(req);
            // 2*720 = 1440mm = 1.44m; price = 3.0 → 4.32
            assertThat(resp.getVeneerCost()).isEqualByComparingTo(new BigDecimal("4.32"));
        }

        @Test
        @DisplayName("totalCost = materialCost + cuttingCost + veneerCost + componentsCost")
        void totalCost_sumOfAllCosts() {
            FillerPanelRequest req = validRequest().build();
            FillerPanelResponse resp = service.calculateFillerPanel(req);

            BigDecimal expected = resp.getMaterialCost()
                    .add(resp.getCuttingCost())
                    .add(resp.getVeneerCost())
                    .add(resp.getComponentsCost());

            assertThat(resp.getTotalCost()).isEqualByComparingTo(expected);
        }

        @Test
        @DisplayName("Komponenty — 1 oklejina gdy veneerShortEdges=1")
        void components_oneVeneerComponent() {
            FillerPanelRequest req = validRequest().veneerShortEdges(1).build();
            FillerPanelResponse resp = service.calculateFillerPanel(req);
            assertThat(resp.getComponents()).hasSize(1);
        }

        @Test
        @DisplayName("Brak komponentów gdy veneer=0")
        void components_emptyWhenNoVeneer() {
            FillerPanelRequest req = validRequest()
                    .veneerShortEdges(0)
                    .veneerLongEdges(0)
                    .build();
            FillerPanelResponse resp = service.calculateFillerPanel(req);
            assertThat(resp.getComponents()).isEmpty();
        }

        @Test
        @DisplayName("Katalog cen powinien nadpisac domyslny koszt ciecia i okleiny")
        void catalogPricesShouldOverrideDefaultCuttingAndVeneerCosts() {
            PriceCatalogFacade priceCatalogFacade = Mockito.mock(PriceCatalogFacade.class);
            ReflectionTestUtils.setField(service, "priceCatalogFacade", priceCatalogFacade);
            when(priceCatalogFacade.getPriceByName(KitchenPriceCatalogKeys.FILLER_CUTTING_PER_METER))
                    .thenReturn(java.util.Optional.of(PriceEntryDto.builder()
                            .price(new BigDecimal("4.00"))
                            .build()));
            when(priceCatalogFacade.getPriceByName(KitchenPriceCatalogKeys.FILLER_VENEER_PER_METER))
                    .thenReturn(java.util.Optional.of(PriceEntryDto.builder()
                            .price(new BigDecimal("5.00"))
                            .build()));

            FillerPanelRequest req = validRequest()
                    .widthMm(50)
                    .heightMm(720)
                    .veneerShortEdges(1)
                    .veneerLongEdges(0)
                    .build();

            FillerPanelResponse resp = service.calculateFillerPanel(req);

            assertThat(resp.getCuttingCost()).isEqualByComparingTo("6.16");
            assertThat(resp.getVeneerCost()).isEqualByComparingTo("0.25");
        }
    }

    // ── calculateFillerPanels (lista) ────────────────────────────────────────

    @Nested
    @DisplayName("calculateFillerPanels()")
    class CalculateFillerPanelsTests {

        @Test
        @DisplayName("Pusta lista — zwraca pustą listę")
        void emptyList_returnsEmpty() {
            assertThat(service.calculateFillerPanels(List.of())).isEmpty();
        }

        @Test
        @DisplayName("null — zwraca pustą listę")
        void nullList_returnsEmpty() {
            assertThat(service.calculateFillerPanels(null)).isEmpty();
        }

        @Test
        @DisplayName("Lista 3 blend — zwraca 3 wyniki")
        void threeFillers_returnsThreeResults() {
            List<FillerPanelRequest> requests = List.of(
                    validRequest().widthMm(50).build(),
                    validRequest().widthMm(80).build(),
                    validRequest().widthMm(100).build()
            );
            assertThat(service.calculateFillerPanels(requests)).hasSize(3);
        }
    }
}
