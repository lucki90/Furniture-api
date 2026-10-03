package pl.lucki.furniture_api.domain.board.front.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.ArrayList;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.StandardCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.support.TallScenario;

/**
 * Front klapy w segmencie słupka: jedna płyta na segment, oznaczona numerem segmentu (dobór podnośnika i zawiasów
 * według ustawień segmentu). Zwykłe drzwi segmentów pozostają bez znacznika.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SegmentedFrontCalcStrategy — klapa do góry w segmencie")
class SegmentedFrontFlapTest {

    @Mock
    private PriceCatalogFacade priceCatalogFacade;
    @Mock
    private ComponentCatalogService componentCatalogService;

    @Test
    @DisplayName("klapa 600 u góry: jeden front 592×594 z numerem segmentu 0; drzwi poniżej bez numeru")
    void flapFrontIsTaggedWithSegment() {
        BoardCalculationContext context = BoardCalculationContext.builder()
                .cabinetRequest(TallScenario.tall(600, 2000, 560)
                        .flapUp(600, LiftMechanismTypeEnum.GAS_GTV, 1)
                        .door(1400, FrontTypeEnum.ONE_DOOR, 3)
                        .request())
                .resultBoardList(new ArrayList<>())
                .componentList(new ArrayList<>())
                .priceCatalogFacade(priceCatalogFacade)
                .boardCalculator(new StandardCabinetTypeCalcFormula())
                .componentCatalogService(componentCatalogService)
                .build();

        new SegmentedFrontCalcStrategy().calcFronts(context);

        assertThat(context.resultBoardList())
                .extracting(BoardDto::getBoardName, BoardDto::getSideX, BoardDto::getSideY, BoardDto::getSegmentIndex)
                .containsExactly(tuple("FRONT_NAME", 592, 594, 0), tuple("FRONT_NAME", 1392, 594, null));
    }

    @Test
    @DisplayName("klapa w dół 600 pod drzwiami: jeden front z numerem segmentu 1")
    void dropDownFlapFrontIsTaggedWithSegment() {
        BoardCalculationContext context = BoardCalculationContext.builder()
                .cabinetRequest(TallScenario.tall(600, 2000, 560)
                        .door(1400, FrontTypeEnum.ONE_DOOR, 3)
                        .flapDown(600, 0)
                        .request())
                .resultBoardList(new ArrayList<>())
                .componentList(new ArrayList<>())
                .priceCatalogFacade(priceCatalogFacade)
                .boardCalculator(new StandardCabinetTypeCalcFormula())
                .componentCatalogService(componentCatalogService)
                .build();

        new SegmentedFrontCalcStrategy().calcFronts(context);

        assertThat(context.resultBoardList())
                .extracting(BoardDto::getBoardName, BoardDto::getSideY, BoardDto::getQuantity, BoardDto::getSegmentIndex)
                .containsExactly(tuple("FRONT_NAME", 594, 1, null), tuple("FRONT_NAME", 594, 1, 1));
    }
}
