package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.domain.project.OfferPriceAllocator.CabinetCost;

@DisplayName("OfferPriceAllocator — ceny szafek w ofercie z narzutami")
class OfferPriceAllocatorTest {

    private static CabinetCost cost(String boards, String components, String jobs) {
        return new CabinetCost(new BigDecimal(boards), new BigDecimal(components), new BigDecimal(jobs));
    }

    @Test
    @DisplayName("narzut kategorii trafia do szafek proporcjonalnie do ich kosztu netto")
    void allocatesCategoryTotalsProportionally() {
        List<BigDecimal> prices = OfferPriceAllocator.allocate(
                List.of(cost("600", "200", "100"), cost("400", "300", "100")),
                new BigDecimal("1250.00"),   // płyty 1000 + 25%
                new BigDecimal("575.00"),    // komponenty 500 + 15%
                new BigDecimal("220.00"));   // prace 200 + 10%

        assertThat(prices).containsExactly(new BigDecimal("1090.00"), new BigDecimal("955.00"));
    }

    @Test
    @DisplayName("suma cen szafek równa się dokładnie sumie kategorii mimo zaokrągleń")
    void sumMatchesSubtotalExactly() {
        List<CabinetCost> cabinets = List.of(
                cost("333.33", "10", "1"), cost("333.33", "10", "1"), cost("333.34", "10", "1"));

        List<BigDecimal> prices = OfferPriceAllocator.allocate(
                cabinets, new BigDecimal("1100.01"), new BigDecimal("34.51"), new BigDecimal("3.31"));

        assertThat(prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add)).isEqualByComparingTo("1137.83");
        assertThat(prices).allSatisfy(price -> assertThat(price.scale()).isEqualTo(2));
    }

    @Test
    @DisplayName("brak kosztów lub szafek nie dzieli przez zero")
    void emptyOrZeroCosts() {
        assertThat(OfferPriceAllocator.allocate(List.of(), BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ONE)).isEmpty();
        assertThat(OfferPriceAllocator.allocate(
                List.of(new CabinetCost(null, null, null)), null, BigDecimal.ZERO, BigDecimal.ZERO))
                .containsExactly(new BigDecimal("0.00"));
    }
}
