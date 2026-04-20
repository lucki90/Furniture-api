package pl.lucki.furniture_api.domain.board.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.NavigableMap;
import java.util.TreeMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.calculationFormula.OvenCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.calculator.AbstractDrawerCalc;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcFactory;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;

@ExtendWith(MockitoExtension.class)
@DisplayName("OvenTrayCalculator")
class OvenTrayCalculatorTest {

    @Mock
    private DrawerCalcFactory drawerCalcFactory;

    @Mock
    private PriceCatalogFacade priceCatalogFacade;

    @Mock
    private ComponentCatalogService componentCatalogService;

    private OvenTrayCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new OvenTrayCalculator(drawerCalcFactory);
    }

    private BoardCalculationContext buildContext(DrawerRequest drawerRequest) {
        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .height(720)
                .width(600)
                .depth(560)
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(18)
                        .frontBoardThickness(18)
                        .boxMaterial("CHIPBOARD")
                        .frontMaterial("MDF")
                        .frontColor("WHITE")
                        .build())
                .drawerRequest(drawerRequest)
                .ovenLowerSectionType(OvenLowerSectionTypeEnum.LOW_DRAWER)
                .build();

        return BoardCalculationContext.builder()
                .cabinetRequest(cabinetRequest)
                .resultBoardList(new ArrayList<>())
                .componentList(new ArrayList<>())
                .priceCatalogFacade(priceCatalogFacade)
                .boardCalculator(new OvenCabinetCalcFormula())
                .componentCatalogService(componentCatalogService)
                .build();
    }

    private static final class FailingDrawerCalc extends AbstractDrawerCalc {

        private FailingDrawerCalc() {
            super(DrawerModelEnum.ANTARO_TANDEMBOX, slideLengths(), 200);
        }

        private static NavigableMap<Integer, Integer> slideLengths() {
            NavigableMap<Integer, Integer> map = new TreeMap<>();
            map.put(200, 300);
            return map;
        }

        @Override
        protected void doCalc(BoardCalculationContext context) {
            // not used in this test
        }

        @Override
        protected void doCalcBoardsForFrontHeight(BoardCalculationContext context, int frontHeight) {
            throw new BoardServiceException("ex.calculation.drawer.test.failure",
                    "Simulated drawer failure for oven tray");
        }
    }

    @Nested
    @DisplayName("Validation")
    class ValidationTests {

        @Test
        @DisplayName("Should throw when LOW_DRAWER cabinet has no drawer model")
        void shouldThrowWhenLowDrawerCabinetHasNoDrawerModel() {
            // arrange
            BoardCalculationContext context = buildContext(DrawerRequest.builder().build());

            // act
            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> calculator.calculate(context));

            // assert
            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("DrawerRequest with drawerModel is required for BASE_OVEN LOW_DRAWER calculation",
                    exception.getLogMessage());
        }

        @Test
        @DisplayName("Should throw when drawer calculator does not support internal boards")
        void shouldThrowWhenDrawerCalculatorDoesNotSupportInternalBoards() {
            // arrange
            BoardCalculationContext context = buildContext(DrawerRequest.builder()
                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                    .build());
            DrawerCalcInterface unsupportedCalculator = ctx -> {
            };
            when(drawerCalcFactory.createCalculator(DrawerModelEnum.ANTARO_TANDEMBOX))
                    .thenReturn(unsupportedCalculator);

            // act
            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> calculator.calculate(context));

            // assert
            assertEquals("ex.calculation.drawer.unsupported", exception.getCode());
            assertEquals(
                    "Drawer calculator must extend AbstractDrawerCalc for BASE_OVEN LOW_DRAWER: ANTARO_TANDEMBOX",
                    exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("Failure propagation")
    class FailurePropagationTests {

        @Test
        @DisplayName("Should propagate drawer calculation failures instead of returning partial result")
        void shouldPropagateDrawerCalculationFailures() {
            // arrange
            BoardCalculationContext context = buildContext(DrawerRequest.builder()
                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                    .build());
            when(drawerCalcFactory.createCalculator(DrawerModelEnum.ANTARO_TANDEMBOX))
                    .thenReturn(new FailingDrawerCalc());

            // act
            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> calculator.calculate(context));

            // assert
            assertEquals("ex.calculation.drawer.test.failure", exception.getCode());
            assertEquals("Simulated drawer failure for oven tray", exception.getLogMessage());
        }
    }
}
