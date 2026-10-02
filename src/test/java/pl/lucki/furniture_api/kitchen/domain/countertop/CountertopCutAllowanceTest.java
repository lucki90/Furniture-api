package pl.lucki.furniture_api.kitchen.domain.countertop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.layout.CabinetPositionCalculator;

/**
 * Zapas na docięcie: wydłuża każdą formatkę blatu o zapas na obu końcach w rozkroju i wycenie, nie zmienia przebiegu
 * blatu ani długości segmentu. Każda nazwana cena w cenniku testowym = 100 zł, nawisy boczne 0 mm.
 */
@DisplayName("CountertopCalculationService — zapas na docięcie")
class CountertopCutAllowanceTest {

    private final CountertopCalculationService service = new CountertopCalculationService(
            priceCatalog(), new CabinetPositionCalculator());

    private static PriceCatalogFacade priceCatalog() {
        PriceCatalogFacade facade = mock(PriceCatalogFacade.class);
        when(facade.getPriceByName(anyString()))
                .thenReturn(Optional.of(PriceEntryDto.builder().price(new BigDecimal("100.00")).build()));
        return facade;
    }

    private static List<ProjectCabinetRequest> cabinets(int count) {
        return IntStream.range(0, count)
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

    private CountertopResponse calculate(int cabinetCount, int cutAllowanceMm) {
        return service.calculateCountertop(cabinets(cabinetCount), CountertopRequest.builder().build(),
                cabinetCount * 600, 100, CountertopRunConstraints.NONE, cutAllowanceMm);
    }

    @Test
    @DisplayName("bez zapasu formatka ma długość segmentu")
    void noAllowance_cutLengthEqualsLength() {
        CountertopSegmentResponse segment = calculate(2, 0).getSegments().get(0);

        assertThat(segment.getLengthMm()).isEqualTo(1200);
        assertThat(segment.getCutLengthMm()).isEqualTo(1200);
    }

    @Test
    @DisplayName("zapas wydłuża formatkę na obu końcach i podnosi koszt materiału i cięcia, ale nie oklejania")
    void allowance_extendsCutLengthAndCost() {
        CountertopResponse without = calculate(2, 0);
        CountertopResponse with = calculate(2, 20);
        CountertopSegmentResponse segment = with.getSegments().get(0);

        assertThat(with.getTotalLengthMm()).isEqualTo(1200);
        assertThat(segment.getLengthMm()).isEqualTo(1200);
        assertThat(segment.getCutLengthMm()).isEqualTo(1240);
        // Materiał: 1,24 m × 0,6 m × 100 zł zamiast 1,2 m × 0,6 m × 100 zł.
        assertThat(segment.getMaterialCost()).isEqualByComparingTo("74.40");
        assertThat(without.getSegments().get(0).getMaterialCost()).isEqualByComparingTo("72.00");
        assertThat(segment.getCuttingCost()).isGreaterThan(without.getSegments().get(0).getCuttingCost());
        assertThat(segment.getEdgingCost()).isEqualByComparingTo(without.getSegments().get(0).getEdgingCost());
    }

    @Test
    @DisplayName("formatka z zapasem mieści się na płycie: segment jest krótszy o oba zapasy")
    void allowance_keepsCutLengthWithinBoard() {
        CountertopResponse response = calculate(8, 20);

        assertThat(response.getSegments()).hasSize(2);
        assertThat(response.getSegments().get(0).getLengthMm())
                .isEqualTo(CountertopConstants.MAX_SEGMENT_LENGTH_MM - 40);
        assertThat(response.getSegments()).allSatisfy(segment ->
                assertThat(segment.getCutLengthMm()).isLessThanOrEqualTo(CountertopConstants.MAX_SEGMENT_LENGTH_MM));
    }
}
