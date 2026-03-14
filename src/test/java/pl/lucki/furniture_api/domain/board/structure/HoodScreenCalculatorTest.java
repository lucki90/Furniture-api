package pl.lucki.furniture_api.domain.board.structure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.HOOD_SCREEN;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.calculationFormula.StandardCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

@DisplayName("HoodScreenCalculator Tests")
class HoodScreenCalculatorTest {

    private HoodScreenCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new HoodScreenCalculator();
    }

    private BoardCalculationContext buildContext(CabinetRequest request) {
        CabinetTypeCalcFormulaInterface formula = new StandardCabinetTypeCalcFormula();
        return BoardCalculationContext.builder()
                .cabinetRequest(request)
                .resultBoardList(new ArrayList<>())
                .componentList(new ArrayList<ComponentDto>())
                .priceCatalogFacade(mock(PriceCatalogFacade.class))
                .boardCalculator(formula)
                .componentCatalogService(mock(ComponentCatalogService.class))
                .build();
    }

    private CabinetRequest buildHoodRequest(boolean screenEnabled, int screenHeightMm) {
        return CabinetRequest.builder()
                .width(600)
                .height(500)
                .depth(350)
                .hoodScreenEnabled(screenEnabled)
                .hoodScreenHeightMm(screenHeightMm)
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(18)
                        .boxMaterial(MaterialCode.BOARD_CHIPBOARD)
                        .build())
                .build();
    }

    @Nested
    @DisplayName("No board added when screen is disabled or height is zero")
    class SkipTests {

        @Test
        @DisplayName("Should add no board when hoodScreenEnabled = false")
        void shouldNotAddBoardWhenScreenDisabled() {
            CabinetRequest request = buildHoodRequest(false, 0);
            BoardCalculationContext context = buildContext(request);

            calculator.calculate(context);

            assertThat(context.resultBoardList()).isEmpty();
        }

        @Test
        @DisplayName("Should add no board when hoodScreenEnabled = true but screenHeightMm = 0")
        void shouldNotAddBoardWhenScreenHeightIsZero() {
            CabinetRequest request = buildHoodRequest(true, 0);
            BoardCalculationContext context = buildContext(request);

            calculator.calculate(context);

            assertThat(context.resultBoardList()).isEmpty();
        }

        @Test
        @DisplayName("Should add no board when hoodScreenEnabled = true but screenHeightMm is negative")
        void shouldNotAddBoardWhenScreenHeightIsNegative() {
            CabinetRequest request = buildHoodRequest(true, -10);
            BoardCalculationContext context = buildContext(request);

            calculator.calculate(context);

            assertThat(context.resultBoardList()).isEmpty();
        }
    }

    @Nested
    @DisplayName("One board added when screen is enabled with valid height")
    class AddBoardTests {

        @Test
        @DisplayName("Should add exactly one HOOD_SCREEN board when screen is enabled")
        void shouldAddOneBoardWhenScreenEnabled() {
            CabinetRequest request = buildHoodRequest(true, 100);
            BoardCalculationContext context = buildContext(request);

            calculator.calculate(context);

            assertThat(context.resultBoardList()).hasSize(1);
        }

        @Test
        @DisplayName("Board quantity should be 1")
        void boardQuantityShouldBeOne() {
            CabinetRequest request = buildHoodRequest(true, 100);
            BoardCalculationContext context = buildContext(request);
            calculator.calculate(context);

            BoardDto board = context.resultBoardList().get(0);
            assertThat(board.getQuantity()).isEqualTo(1);
        }

        @Test
        @DisplayName("Board sideX (depth into cabinet) should equal hoodScreenHeightMm")
        void boardSideXShouldEqualScreenHeight() {
            int screenHeight = 120;
            CabinetRequest request = buildHoodRequest(true, screenHeight);
            BoardCalculationContext context = buildContext(request);
            calculator.calculate(context);

            BoardDto board = context.resultBoardList().get(0);
            assertThat(board.getSideX()).isEqualTo(screenHeight);
        }

        @Test
        @DisplayName("Board sideY should equal shelfWidth of the formula (internal cabinet width)")
        void boardSideYShouldEqualShelfWidth() {
            CabinetRequest request = buildHoodRequest(true, 100);
            BoardCalculationContext context = buildContext(request);
            calculator.calculate(context);

            StandardCabinetTypeCalcFormula formula = new StandardCabinetTypeCalcFormula();
            int expectedWidth = formula.shelfWidth(request);
            BoardDto board = context.resultBoardList().get(0);
            assertThat(board.getSideY()).isEqualTo(expectedWidth);
        }

        @Test
        @DisplayName("Board veneerY should be 1 (front edge visible)")
        void boardVeneerYShouldBeOne() {
            CabinetRequest request = buildHoodRequest(true, 100);
            BoardCalculationContext context = buildContext(request);
            calculator.calculate(context);

            BoardDto board = context.resultBoardList().get(0);
            assertThat(board.getVeneerY()).isEqualTo(1);
        }

        @Test
        @DisplayName("Board veneerX should be 0 (side edges hidden)")
        void boardVeneerXShouldBeZero() {
            CabinetRequest request = buildHoodRequest(true, 100);
            BoardCalculationContext context = buildContext(request);
            calculator.calculate(context);

            BoardDto board = context.resultBoardList().get(0);
            assertThat(board.getVeneerX()).isEqualTo(0);
        }

        @Test
        @DisplayName("Board name should be HOOD_SCREEN")
        void boardNameShouldBeHoodScreen() {
            CabinetRequest request = buildHoodRequest(true, 100);
            BoardCalculationContext context = buildContext(request);
            calculator.calculate(context);

            BoardDto board = context.resultBoardList().get(0);
            assertThat(board.getBoardName()).isEqualTo(HOOD_SCREEN.name());
        }

        @Test
        @DisplayName("Board thickness should equal boxBoardThickness from material request")
        void boardThicknessShouldEqualMaterialThickness() {
            CabinetRequest request = buildHoodRequest(true, 100);
            BoardCalculationContext context = buildContext(request);
            calculator.calculate(context);

            BoardDto board = context.resultBoardList().get(0);
            assertThat(board.getBoardThickness()).isEqualTo(18);
        }

        @Test
        @DisplayName("Should correctly calculate screen at minimum height (50mm)")
        void shouldCalculateScreenAtMinHeight() {
            CabinetRequest request = buildHoodRequest(true, 50);
            BoardCalculationContext context = buildContext(request);
            calculator.calculate(context);

            assertThat(context.resultBoardList()).hasSize(1);
            assertThat(context.resultBoardList().get(0).getSideX()).isEqualTo(50);
        }

        @Test
        @DisplayName("Should correctly calculate screen at maximum height (200mm)")
        void shouldCalculateScreenAtMaxHeight() {
            CabinetRequest request = buildHoodRequest(true, 200);
            BoardCalculationContext context = buildContext(request);
            calculator.calculate(context);

            assertThat(context.resultBoardList()).hasSize(1);
            assertThat(context.resultBoardList().get(0).getSideX()).isEqualTo(200);
        }
    }
}
