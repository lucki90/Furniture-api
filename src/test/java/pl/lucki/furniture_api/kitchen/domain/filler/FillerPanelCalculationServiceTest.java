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

@DisplayName("FillerPanelCalculationService")
class FillerPanelCalculationServiceTest {

    private FillerPanelCalculationService service;

    @BeforeEach
    void setUp() {
        service = new FillerPanelCalculationService();
    }

    private FillerPanelRequest.FillerPanelRequestBuilder validRequest() {
        return FillerPanelRequest.builder()
                .fillerType(FillerPanelType.SIDE_FILLER)
                .widthMm(50)
                .heightMm(720)
                .thicknessMm(18)
                .veneerShortEdges(1)
                .veneerLongEdges(0);
    }

    @Nested
    @DisplayName("Walidacja requestu")
    class ValidationTests {

        @Test
        @DisplayName("Szerokość poniżej minimum rzuca wyjątek")
        void widthBelowMin_throwsException() {
            FillerPanelRequest req = validRequest().widthMm(19).build();

            assertThatThrownBy(() -> service.calculateFillerPanel(req))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .extracting("code")
                    .isEqualTo("ex.validation.kitchen.filler.width.too.small");
        }

        @Test
        @DisplayName("Szerokość powyżej maksimum rzuca wyjątek")
        void widthAboveMax_throwsException() {
            FillerPanelRequest req = validRequest().widthMm(301).build();

            assertThatThrownBy(() -> service.calculateFillerPanel(req))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .extracting("code")
                    .isEqualTo("ex.validation.kitchen.filler.width.too.large");
        }
    }

    @Nested
    @DisplayName("Pricing")
    class PricingTests {

        @Test
        @DisplayName("Bez cen w katalogu wszystkie koszty pricingowe są równe zero")
        void withoutCatalogPrices_returnsZeroCosts() {
            FillerPanelResponse resp = service.calculateFillerPanel(validRequest().build());

            assertThat(resp.getMaterialCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(resp.getCuttingCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(resp.getVeneerCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(resp.isMaterialPriceConfigured()).isFalse();
            assertThat(resp.isCuttingPriceConfigured()).isFalse();
            assertThat(resp.isVeneerPriceConfigured()).isFalse();
        }

        @Test
        @DisplayName("Brakujące ceny są raportowane w metadanych response")
        void missingPrices_areReportedInResponseMetadata() {
            FillerPanelResponse resp = service.calculateFillerPanel(validRequest()
                    .materialCode("CHIPBOARD")
                    .colorCode("WHITE")
                    .build());

            assertThat(resp.isPricingComplete()).isFalse();
            assertThat(resp.getMissingPriceEntries())
                    .containsExactlyInAnyOrder(
                            "board:CHIPBOARD:18:WHITE",
                            KitchenPriceCatalogKeys.FILLER_CUTTING_PER_METER,
                            KitchenPriceCatalogKeys.FILLER_VENEER_PER_METER);
        }

        @Test
        @DisplayName("Katalog cen nadpisuje koszt cięcia i okleiny")
        void catalogPricesShouldOverrideCuttingAndVeneerCosts() {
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

            FillerPanelResponse resp = service.calculateFillerPanel(validRequest().build());

            assertThat(resp.getCuttingCost()).isEqualByComparingTo("6.16");
            assertThat(resp.getVeneerCost()).isEqualByComparingTo("0.25");
            assertThat(resp.isCuttingPriceConfigured()).isTrue();
            assertThat(resp.isVeneerPriceConfigured()).isTrue();
        }

        @Test
        @DisplayName("Katalog cen płyty nadpisuje koszt materiału")
        void catalogBoardPriceShouldOverrideMaterialCost() {
            PriceCatalogFacade priceCatalogFacade = Mockito.mock(PriceCatalogFacade.class);
            ReflectionTestUtils.setField(service, "priceCatalogFacade", priceCatalogFacade);
            when(priceCatalogFacade.getPrice(KitchenPriceCatalogKeys.fillerBoard("CHIPBOARD", 18, "WHITE")))
                    .thenReturn(java.util.Optional.of(PriceEntryDto.builder()
                            .price(new BigDecimal("80.00"))
                            .build()));

            FillerPanelResponse resp = service.calculateFillerPanel(validRequest()
                    .materialCode("CHIPBOARD")
                    .colorCode("WHITE")
                    .build());

            assertThat(resp.getMaterialCost()).isEqualByComparingTo("2.88");
            assertThat(resp.isMaterialPriceConfigured()).isTrue();
        }
    }

    @Nested
    @DisplayName("Pozostałe zachowanie")
    class OtherBehaviorTests {

        @Test
        @DisplayName("Komponenty okleiny pozostają liczone niezależnie od ceny katalogowej")
        void components_areStillCalculated() {
            FillerPanelResponse resp = service.calculateFillerPanel(validRequest().veneerShortEdges(1).build());

            assertThat(resp.getComponents()).hasSize(1);
        }

        @Test
        @DisplayName("Lista requestów zwraca tyle wyników ile wejść")
        void listCalculation_returnsSameNumberOfResults() {
            List<FillerPanelRequest> requests = List.of(
                    validRequest().widthMm(50).build(),
                    validRequest().widthMm(80).build(),
                    validRequest().widthMm(100).build());

            assertThat(service.calculateFillerPanels(requests)).hasSize(3);
        }
    }
}
