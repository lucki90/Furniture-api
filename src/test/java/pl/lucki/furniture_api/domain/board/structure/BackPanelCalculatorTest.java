package pl.lucki.furniture_api.domain.board.structure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

@ExtendWith(MockitoExtension.class)
@DisplayName("BackPanelCalculator")
class BackPanelCalculatorTest {

    private BackPanelCalculator calculator;

    @Mock
    private CabinetTypeCalcFormulaInterface boardCalculator;

    @Mock
    private PriceCatalogFacade priceCatalogFacade;

    @Mock
    private ComponentCatalogService componentCatalogService;

    @BeforeEach
    void setUp() {
        calculator = new BackPanelCalculator();
    }

    private BoardCalculationContext context(CabinetRequest cabinetRequest) {
        return BoardCalculationContext.builder()
                .cabinetRequest(cabinetRequest)
                .resultBoardList(new ArrayList<>())
                .componentList(new ArrayList<>())
                .priceCatalogFacade(priceCatalogFacade)
                .boardCalculator(boardCalculator)
                .drawerCalcFactory(null)
                .componentCatalogService(componentCatalogService)
                .build();
    }

    @Nested
    @DisplayName("calculate()")
    class CalculateTests {

        @Test
        @DisplayName("should add single HDF back panel for regular cabinet")
        void shouldAddSingleBackPanelForRegularCabinet() {
            // arrange
            CabinetRequest cabinetRequest = CabinetRequest.builder()
                    .needBacks(true)
                    .build();
            when(boardCalculator.backHeightHDF(cabinetRequest)).thenReturn(700);
            when(boardCalculator.backWidthHDF(cabinetRequest)).thenReturn(564);
            when(boardCalculator.hdfThickness()).thenReturn(3);
            when(boardCalculator.isCornerLShaped()).thenReturn(false);

            BoardCalculationContext context = context(cabinetRequest);

            // act
            calculator.calculate(context);

            // assert
            assertThat(context.resultBoardList())
                    .singleElement()
                    .extracting(
                            BoardDto::getQuantity,
                            BoardDto::getSideX,
                            BoardDto::getSideY,
                            BoardDto::getBoardThickness,
                            BoardDto::getColor,
                            BoardDto::getMaterial,
                            BoardDto::getBoardName)
                    .containsExactly(1, 700, 564, 3, "WHITE", "HDF", "HDF_NAME");
        }

        @Test
        @DisplayName("should add HDF for wall A + laminated 18mm panel for wall B (corner L-shape, Iteracja 2 [A3])")
        void shouldAddSecondBackPanelForCornerCabinet() {
            // arrange — książka str. 173 (sekcja 7): ramię B = płyta lam. 18mm (NIE HDF)
            CabinetRequest cabinetRequest = CabinetRequest.builder()
                    .needBacks(true)
                    .height(720)
                    .materialRequest(MaterialRequest.builder()
                            .boxBoardThickness(18)
                            .boxColor("WHITE")
                            .boxVeneerColor("WHITE")
                            .boxMaterial("CHIPBOARD")
                            .build())
                    .build();
            when(boardCalculator.backHeightHDF(cabinetRequest)).thenReturn(700);
            when(boardCalculator.backWidthHDF(cabinetRequest)).thenReturn(564);
            when(boardCalculator.backWidthHDFWallB(cabinetRequest)).thenReturn(412);
            when(boardCalculator.hdfThickness()).thenReturn(3);
            when(boardCalculator.isCornerLShaped()).thenReturn(true);

            BoardCalculationContext context = context(cabinetRequest);

            // act
            calculator.calculate(context);

            // assert
            assertThat(context.resultBoardList()).hasSize(2);

            // 1. HDF dla ramienia A: 700 × 564 × 3mm
            BoardDto wallA = context.resultBoardList().get(0);
            assertThat(wallA.getBoardName()).isEqualTo("HDF_NAME");
            assertThat(wallA.getSideX()).isEqualTo(700);
            assertThat(wallA.getSideY()).isEqualTo(564);
            assertThat(wallA.getBoardThickness()).isEqualTo(3);

            // 2. Laminat 18mm dla ramienia B: W (720) × B (412) — Iteracja 2 [A3]
            BoardDto wallB = context.resultBoardList().get(1);
            assertThat(wallB.getBoardName()).isEqualTo("CORNER_BACK_PANEL_B");
            assertThat(wallB.getSideX()).isEqualTo(720);          // pełna wysokość korpusu W
            assertThat(wallB.getSideY()).isEqualTo(412);
            assertThat(wallB.getBoardThickness()).isEqualTo(18);  // płyta lam. (NIE 3mm HDF)
            assertThat(wallB.getMaterial()).isEqualTo("CHIPBOARD");
        }

        @Test
        @DisplayName("should not add panels when backs are disabled")
        void shouldNotAddPanelsWhenBacksDisabled() {
            // arrange
            CabinetRequest cabinetRequest = CabinetRequest.builder()
                    .needBacks(false)
                    .build();

            BoardCalculationContext context = context(cabinetRequest);

            // act
            calculator.calculate(context);

            // assert
            assertThat(context.resultBoardList()).isEmpty();
        }

        @Test
        @DisplayName("should not add panels when calculated HDF height is zero")
        void shouldNotAddPanelsWhenBackHeightIsZero() {
            // arrange
            CabinetRequest cabinetRequest = CabinetRequest.builder()
                    .needBacks(true)
                    .build();
            when(boardCalculator.backHeightHDF(cabinetRequest)).thenReturn(0);

            BoardCalculationContext context = context(cabinetRequest);

            // act
            calculator.calculate(context);

            // assert
            assertThat(context.resultBoardList()).isEmpty();
        }
    }
}
