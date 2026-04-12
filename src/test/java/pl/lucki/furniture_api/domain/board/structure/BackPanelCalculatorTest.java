package pl.lucki.furniture_api.domain.board.structure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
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
        @DisplayName("should add second HDF panel for L-shaped corner cabinet")
        void shouldAddSecondBackPanelForCornerCabinet() {
            // arrange
            CabinetRequest cabinetRequest = CabinetRequest.builder()
                    .needBacks(true)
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
            assertThat(context.resultBoardList())
                    .hasSize(2)
                    .extracting(BoardDto::getSideY)
                    .containsExactly(564, 412);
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
}
