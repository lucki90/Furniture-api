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
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.response.CornerCountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;

/**
 * Wycena połączenia blatów w narożniku według typu złącza. Ceny jak w changesecie 50: łyżwa 150, cięcie 45° 80,
 * listwa narożna 25, śruba 3 zł.
 */
@DisplayName("CornerCountertopCalculationService — wycena połączenia")
class CornerCountertopPricingTest {

    private static final Map<String, String> PRICES = Map.of(
            "countertop.joint.lyzwa.per_joint", "150.00",
            "countertop.joint.miter_45.per_joint", "80.00",
            "countertop.strip.corner.pcs", "25.00",
            "countertop.join_bolt.pcs", "3.00");

    private final CornerCountertopCalculationService service = new CornerCountertopCalculationService(priceCatalog());

    private static PriceCatalogFacade priceCatalog() {
        PriceCatalogFacade facade = mock(PriceCatalogFacade.class);
        when(facade.getPriceByName(anyString())).thenAnswer(invocation -> Optional
                .ofNullable(PRICES.get(invocation.<String>getArgument(0)))
                .map(price -> PriceEntryDto.builder().price(new BigDecimal(price)).build()));
        return facade;
    }

    private static WallCalculationSummary wall() {
        return WallCalculationSummary.builder()
                .countertop(CountertopResponse.builder()
                        .enabled(true)
                        .depthMm(600)
                        .thicknessMm(38)
                        .materialType(CountertopMaterialType.LAMINATE)
                        .build())
                .build();
    }

    private CornerCountertopResponse joint(CornerCountertopCalculationService calculator, CornerJointType type) {
        return calculator.calculateCornerCountertop(wall(), wall(), type, 0, 1, 0);
    }

    @Test
    @DisplayName("łyżwa: praca 150 zł i 2 śruby po 3 zł")
    void lyzwa() {
        CornerCountertopResponse result = joint(service, CornerJointType.LYZWA);

        assertThat(result.getJointCost()).isEqualByComparingTo("150.00");
        assertThat(result.getComponents()).singleElement().satisfies(bolts -> {
            assertThat(bolts.getCategory()).isEqualTo(ComponentCategoryEnum.COUNTERTOP_JOIN_BOLT.name());
            assertThat(bolts.getQuantity()).isEqualTo(2.0);
            assertThat(bolts.getPriceEntry().getPrice()).isEqualByComparingTo("3.00");
            assertThat(bolts.getTotalPrice()).isEqualByComparingTo("6.00");
        });
        assertThat(result.getTotalCost()).isEqualByComparingTo("156.00");
        assertThat(result.isPricingComplete()).isTrue();
    }

    @Test
    @DisplayName("cięcie 45°: praca 80 zł i śruby")
    void miter45() {
        CornerCountertopResponse result = joint(service, CornerJointType.MITER_45);

        assertThat(result.getJointCost()).isEqualByComparingTo("80.00");
        assertThat(result.getTotalCost()).isEqualByComparingTo("86.00");
    }

    @Test
    @DisplayName("listwa aluminiowa: bez pozycji pracy, listwa narożna i śruby")
    void aluminumStrip() {
        CornerCountertopResponse result = joint(service, CornerJointType.ALUMINUM_STRIP);

        assertThat(result.getJointCost()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getComponents()).anySatisfy(strip -> {
            assertThat(strip.getCategory()).isEqualTo(ComponentCategoryEnum.COUNTERTOP_STRIP.name());
            assertThat(strip.getModel()).isEqualTo("ALUMINUM_CORNER_38");
            assertThat(strip.getQuantity()).isEqualTo(1.0);
            assertThat(strip.getTotalPrice()).isEqualByComparingTo("25.00");
        });
        assertThat(result.getTotalCost()).isEqualByComparingTo("31.00");
        assertThat(result.isPricingComplete()).isTrue();
    }

    @Test
    @DisplayName("brak cen w cenniku: koszt 0 i lista brakujących pozycji")
    void missingPrices() {
        CornerCountertopResponse result = joint(new CornerCountertopCalculationService(), CornerJointType.LYZWA);

        assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.isPricingComplete()).isFalse();
        assertThat(result.getMissingPriceEntries())
                .containsExactlyInAnyOrder("countertop.joint.lyzwa.per_joint", "countertop.join_bolt.pcs");
    }

    @Test
    @DisplayName("narożnik bez połączenia nie ma kosztu ani brakujących cen")
    void notJoined_noPricing() {
        CornerCountertopResponse result = service.calculateCornerCountertop(
                wall(), wall(), CornerJointType.LYZWA, 0, 1, null);

        assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getMissingPriceEntries()).isEqualTo(List.of());
    }
}
