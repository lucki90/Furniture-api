package pl.lucki.furniture_api.kitchen.domain.countertop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.layout.CabinetPositionCalculator;

/**
 * Wycena łączeń blatu na długości: blat 4800 mm dzieli się na dwa segmenty (jedno łączenie). Śruby i listwa prosta
 * mają ceny z cennika (changeset 50: śruba 3 zł, listwa prosta 20 zł).
 */
@DisplayName("CountertopCalculationService — wycena łączeń na długości")
class CountertopJoinPricingTest {

    private static final int WALL_WIDTH_MM = 4800;

    private static final Map<String, String> JOIN_PRICES = Map.of(
            "countertop.join_bolt.pcs", "3.00",
            "countertop.strip.straight.pcs", "20.00");

    private static PriceCatalogFacade priceCatalog(Map<String, String> prices) {
        PriceCatalogFacade facade = mock(PriceCatalogFacade.class);
        when(facade.getPriceByName(anyString())).thenAnswer(invocation -> Optional
                .ofNullable(prices.get(invocation.<String>getArgument(0)))
                .or(() -> Optional.of("1.00"))
                .map(price -> PriceEntryDto.builder().price(new BigDecimal(price)).build()));
        return facade;
    }

    private static List<ProjectCabinetRequest> cabinets() {
        return java.util.stream.IntStream.range(0, 8)
                .mapToObj(index -> ProjectCabinetRequest.builder()
                        .cabinetId("b" + index)
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                        .openingType(OpeningModelEnum.HANDLE)
                        .height(720)
                        .width(600)
                        .depth(560)
                        .positionX(index * 600)
                        .positionY(0)
                        .shelfQuantity(1)
                        .build())
                .toList();
    }

    private static CountertopResponse calculate(PriceCatalogFacade facade, CountertopJointType jointType) {
        CountertopRequest request = CountertopRequest.builder().jointType(jointType).build();
        return new CountertopCalculationService(facade, new CabinetPositionCalculator())
                .calculateCountertop(cabinets(), request, WALL_WIDTH_MM);
    }

    private static ComponentDto component(CountertopResponse response, ComponentCategoryEnum category) {
        return response.getComponents().stream()
                .filter(component -> component.getCategory().equals(category.name()))
                .findFirst()
                .orElseThrow();
    }

    @Test
    @DisplayName("śruby blatowe przy łączeniu mają cenę z cennika")
    void joinBolts_arePriced() {
        CountertopResponse response = calculate(priceCatalog(JOIN_PRICES), CountertopJointType.NONE);

        ComponentDto bolts = component(response, ComponentCategoryEnum.COUNTERTOP_JOIN_BOLT);
        assertThat(bolts.getQuantity()).isEqualTo(2.0);
        assertThat(bolts.getTotalPrice()).isEqualByComparingTo("6.00");
        assertThat(response.getTotalComponentsCost()).isEqualByComparingTo("6.00");
    }

    @Test
    @DisplayName("listwa prosta przy łączeniu listwą ma cenę z cennika")
    void straightStrip_isPriced() {
        CountertopResponse response = calculate(priceCatalog(JOIN_PRICES), CountertopJointType.ALUMINUM_STRIP);

        ComponentDto strip = component(response, ComponentCategoryEnum.COUNTERTOP_STRIP);
        assertThat(strip.getModel()).isEqualTo("ALUMINUM_38");
        assertThat(strip.getTotalPrice()).isEqualByComparingTo("20.00");
        assertThat(response.getTotalComponentsCost()).isEqualByComparingTo("26.00");
    }

    @Test
    @DisplayName("brak ceny śrub jest raportowany jako brakująca pozycja cennika")
    void missingBoltPrice_isReported() {
        PriceCatalogFacade withoutBolts = mock(PriceCatalogFacade.class);
        when(withoutBolts.getPriceByName(anyString())).thenAnswer(invocation ->
                "countertop.join_bolt.pcs".equals(invocation.getArgument(0))
                        ? Optional.empty()
                        : Optional.of(PriceEntryDto.builder().price(BigDecimal.ONE).build()));
        CountertopResponse missing = calculate(withoutBolts, CountertopJointType.NONE);

        assertThat(missing.isPricingComplete()).isFalse();
        assertThat(missing.getMissingPriceEntries()).containsExactly("countertop.join_bolt.pcs");
    }
}
