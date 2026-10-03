package pl.lucki.furniture_api.domain.board.structure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.lenient;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.support.TallScenario;

/**
 * Plecy słupka z wnękami AGD: osobne plecy dla każdej ciągłej grupy segmentów bez wnęki (przypadki T1, T2, T5 planu
 * {@code _docs/plan-slupek.md}); margines pleców jak w formule ({@code H − backHeightHDF}, tu 4 mm).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BackPanelCalculator — plecy słupka z wnękami AGD")
class BackPanelCalculatorSegmentTest {

    private final BackPanelCalculator calculator = new BackPanelCalculator();

    @Mock
    private CabinetTypeCalcFormulaInterface boardCalculator;

    @Mock
    private PriceCatalogFacade priceCatalogFacade;

    @Mock
    private ComponentCatalogService componentCatalogService;

    private List<BoardDto> backPanels(CabinetRequest request) {
        request.setNeedBacks(true);
        lenient().when(boardCalculator.backHeightHDF(request)).thenReturn(request.getHeight() - 4);
        lenient().when(boardCalculator.backWidthHDF(request)).thenReturn(request.getWidth() - 4);
        lenient().when(boardCalculator.hdfThickness()).thenReturn(3);
        BoardCalculationContext context = BoardCalculationContext.builder()
                .cabinetRequest(request)
                .resultBoardList(new ArrayList<>())
                .componentList(new ArrayList<>())
                .priceCatalogFacade(priceCatalogFacade)
                .boardCalculator(boardCalculator)
                .componentCatalogService(componentCatalogService)
                .build();
        calculator.calculate(context);
        return context.resultBoardList();
    }

    @Test
    @DisplayName("T1: słupek bez wnęk AGD — jedne plecy na całą wysokość (jak dotąd)")
    void t1SingleBackPanel() {
        assertThat(backPanels(TallScenario.t1DoorAndDrawers().request()))
                .extracting(BoardDto::getSideX, BoardDto::getSideY, BoardDto::getBoardName)
                .containsExactly(tuple(1996, 596, "HDF_NAME"));
    }

    @Test
    @DisplayName("T2: plecy nad i pod piekarnikiem (796 i 696), za wnęką brak pleców")
    void t2BackPanelsAroundOven() {
        assertThat(backPanels(TallScenario.t2Oven().request()))
                .extracting(BoardDto::getQuantity, BoardDto::getSideX, BoardDto::getSideY)
                .containsExactly(tuple(1, 796, 596), tuple(1, 696, 596));
    }

    @Test
    @DisplayName("T5: mikrofala nad piekarnikiem — plecy tylko za drzwiami (596) i szufladami (523)")
    void t5BackPanelsAroundMicrowaveAndOven() {
        assertThat(backPanels(TallScenario.t5MicrowaveAndOven().request()))
                .extracting(BoardDto::getSideX)
                .containsExactly(596, 523);
    }

    @Test
    @DisplayName("lodówka w zabudowie z sekcjami — jedne plecy jak dotąd (sekcja lodówki to nie wnęka bez pleców)")
    void fridgeSectionsKeepSingleBackPanel() {
        CabinetRequest fridge = CabinetRequest.builder()
                .width(600)
                .height(2000)
                .segments(List.of(
                        SegmentRequest.builder().segmentType(SegmentTypeEnum.OPEN_SHELF).height(400).orderIndex(0)
                                .build(),
                        SegmentRequest.builder().segmentType(SegmentTypeEnum.FRIDGE_BUILT_IN).height(1600)
                                .orderIndex(1).build()))
                .build();

        assertThat(backPanels(fridge)).extracting(BoardDto::getSideX).containsExactly(1996);
    }
}
