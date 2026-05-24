package pl.lucki.furniture_api.domain.board.drawer.calculator.impl;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerFrontDetail;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.AntaroHeightTypeEnum;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.exception.DrawerCalculationException;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService.DrawerSystemDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

@ExtendWith(MockitoExtension.class)
class AntaroBlumDrawerCalcTest {

    private static final int MIN_SLIDE_ADJUSTED_DEPTH = 270;
    private static final NavigableMap<Integer, Integer> SLIDE_LENGTH_MAP;

    static {
        TreeMap<Integer, Integer> slide = new TreeMap<>();
        slide.put(300, 270);
        slide.put(350, 300);
        slide.put(400, 350);
        slide.put(450, 400);
        slide.put(500, 450);
        slide.put(550, 500);
        slide.put(600, 550);
        slide.put(650, 600);
        slide.put(Integer.MAX_VALUE, 650);
        SLIDE_LENGTH_MAP = Collections.unmodifiableNavigableMap(slide);
    }

    @Mock
    private DomainConfigService domainConfigService;

    private AntaroBlumDrawerCalc calculator;

    @BeforeEach
    void setUp() {
        when(domainConfigService.getSlideLengthMap("ANTARO")).thenReturn(SLIDE_LENGTH_MAP);
        when(domainConfigService.getDrawerSystem("ANTARO"))
                .thenReturn(Optional.of(new DrawerSystemDto("ANTARO", 16, MIN_SLIDE_ADJUSTED_DEPTH, SLIDE_LENGTH_MAP)));
        calculator = new AntaroBlumDrawerCalc(domainConfigService);
    }

    private BoardCalculationContext createTestContext(int internalDepth, int internalWidth, int frontHeight) {
        CabinetTypeCalcFormulaInterface boardCalculator = mock(CabinetTypeCalcFormulaInterface.class);
        when(boardCalculator.internalDepth(any())).thenReturn(internalDepth);
        when(boardCalculator.internalWidth(any())).thenReturn(internalWidth);
        when(boardCalculator.singleFrontWidth(any(), any(Integer.class))).thenReturn(internalWidth - 4);
        when(boardCalculator.antaroTandemboxDrawerThickness()).thenReturn(16);

        PriceCatalogFacade priceFacade = mock(PriceCatalogFacade.class);
        when(priceFacade.getPrice(any(BoardPriceKey.class)))
                .thenReturn(Optional.of(PriceEntryDto.builder().price(BigDecimal.TEN).build()));
        when(priceFacade.getPrice(any(ComponentPriceKey.class)))
                .thenReturn(Optional.of(PriceEntryDto.builder().price(BigDecimal.TEN).build()));

        List<DrawerFrontDetail> frontDetails = List.of(
                DrawerFrontDetail.builder().height(frontHeight).name("Front1").build()
        );

        DrawerRequest drawerRequest = DrawerRequest.builder()
                .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                .drawerQuantity(1)
                .drawerFrontDetails(frontDetails)
                .build();

        MaterialRequest materialRequest = MaterialRequest.builder()
                .boxMaterial("CHIPBOARD")
                .boxBoardThickness(18)
                .boxColor("WHITE")
                .boxVeneerColor("oak")
                .frontMaterial("MDF")
                .frontBoardThickness(18)
                .frontColor("WHITE")
                .build();

        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .drawerRequest(drawerRequest)
                .materialRequest(materialRequest)
                .height(720)
                .width(600)
                .depth(560)
                .build();

        return BoardCalculationContext.builder()
                .cabinetRequest(cabinetRequest)
                .resultBoardList(new ArrayList<>())
                .componentList(new ArrayList<>())
                .priceCatalogFacade(priceFacade)
                .boardCalculator(boardCalculator)
                .componentCatalogService(mock(ComponentCatalogService.class))
                .build();
    }

    @Nested
    class Constructor {

        @Test
        void constructor_shouldCreateValidInstance() {
            // Act & Assert
            assertDoesNotThrow(() -> new AntaroBlumDrawerCalc(domainConfigService));
        }

        @Test
        void constructor_shouldUseAntaroSystemSpec() {
            // The calculator should use AntaroSystemSpec values
            // We verify this indirectly through slide length calculation
            AntaroBlumDrawerCalc calc = new AntaroBlumDrawerCalc(domainConfigService);

            // MIN_SLIDE_ADJUSTED_DEPTH = 270
            // So internalDepth = 273 (273 - 3 = 270) should be the minimum valid depth
            assertDoesNotThrow(() -> calc.drawerSlideLength(273));
        }
    }

    @Nested
    class DrawerSlideLength {

        @ParameterizedTest
        @CsvSource({
                "303, 270",   // adjustedDepth = 300, slide = 270
                "353, 300",   // adjustedDepth = 350, slide = 300
                "403, 350",   // adjustedDepth = 400, slide = 350
                "453, 400",   // adjustedDepth = 450, slide = 400
                "503, 450",   // adjustedDepth = 500, slide = 450
                "553, 500",   // adjustedDepth = 550, slide = 500
                "603, 550",   // adjustedDepth = 600, slide = 550
                "653, 600",   // adjustedDepth = 650, slide = 600
                "700, 650",   // adjustedDepth = 697, slide = 650 (MAX_VALUE)
        })
        void drawerSlideLength_shouldReturnCorrectValue(int internalDepth, int expectedSlide) {
            // Act
            int slideLength = calculator.drawerSlideLength(internalDepth);

            // Assert
            assertEquals(expectedSlide, slideLength);
        }

        @Test
        void drawerSlideLength_atMinimumValidDepth_shouldReturnMinSlide() {
            // Antaro min adjusted depth is 270, so internal depth = 273 (273 - 3 = 270)
            int minInternalDepth = MIN_SLIDE_ADJUSTED_DEPTH + 3;

            // Act
            int slideLength = calculator.drawerSlideLength(minInternalDepth);

            // Assert
            assertEquals(270, slideLength);
        }

        @ParameterizedTest
        @ValueSource(ints = {272, 250, 200, 100})
        void drawerSlideLength_withTooShallowDepth_shouldThrowException(int internalDepth) {
            // Act & Assert
            assertThrows(DrawerCalculationException.class,
                    () -> calculator.drawerSlideLength(internalDepth));
        }
    }

    @Nested
    class DrawerBackHeight {

        @ParameterizedTest
        @CsvSource({
                "94, 69",    // adjustedHeight = 84, ceiling entry (key 84) gives 69
                "126, 84",   // adjustedHeight = 116, ceiling entry (key 116) gives 84
                "145, 116",  // adjustedHeight = 135, ceiling entry (key 135) gives 116
                "177, 167",  // adjustedHeight = 167, ceiling entry (key 167) gives 167
                "200, 199",  // adjustedHeight = 190, ceiling entry (key MAX_VALUE) gives 199
        })
        void drawerBackHeight_shouldReturnCorrectValue(int frontHeight, int expectedBackHeight) {
            // Act
            int backHeight = calculator.drawerBackHeight(frontHeight);

            // Assert
            assertEquals(expectedBackHeight, backHeight);
        }

        @Test
        void drawerBackHeight_atMinimumValidHeight_shouldNotThrow() {
            // MIN_BACK_ADJUSTED_HEIGHT = 69
            // BACK_HEIGHT_OFFSET = 10
            // So frontHeight = 79 gives adjustedHeight = 69
            assertDoesNotThrow(() -> calculator.drawerBackHeight(79));
        }

        @ParameterizedTest
        @ValueSource(ints = {78, 70, 50, 0})
        void drawerBackHeight_withTooShortHeight_shouldThrowException(int frontHeight) {
            // Act & Assert
            assertThrows(DrawerCalculationException.class,
                    () -> calculator.drawerBackHeight(frontHeight));
        }
    }

    @Nested
    class CalcDrawers {

        @Test
        void calcDrawers_shouldAddBoardsToContext() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150);

            // Act
            calculator.calcDrawers(context);

            // Assert
            List<BoardDto> boards = context.resultBoardList();
            assertAll(
                    () -> assertNotNull(boards),
                    () -> assertTrue(boards.size() >= 2, "Should add at least base and back boards")
            );
        }

        @Test
        void calcDrawers_shouldAddComponentsForEachDrawer() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150);

            // Act
            calculator.calcDrawers(context);

            // Assert
            List<ComponentDto> components = context.componentList();
            assertAll(
                    () -> assertNotNull(components),
                    () -> assertEquals(1, components.size(), "Should add one component per drawer front")
            );
        }

        @ParameterizedTest(name = "frontHeight={0}mm → variant token = {1}")
        @CsvSource({
                // frontHeight 100 → adjusted 90 → M
                "100, M",
                // frontHeight 150 → adjusted 140 → C (adj 140 > 135 → C)
                "150, C",
                // frontHeight 79 → adjusted 69 (= MIN) → N
                "79,  N",
                // frontHeight 200 → adjusted 190 → D (>167)
                "200, D",
                // frontHeight 130 → adjusted 120 → K
                "130, K"
        })
        void getComponentVariant_shouldReturnAntaroHeightToken(int frontHeight, String expectedVariant) {
            String variant = calculator.drawerHeightType(frontHeight).name();
            assertEquals(expectedVariant, variant);
            assertEquals(AntaroHeightTypeEnum.valueOf(expectedVariant), calculator.drawerHeightType(frontHeight));
        }

        @Test
        void calcDrawers_componentModelShouldIncludeHeightVariant() {
            // frontHeight = 150 → adjusted 140 → C (back 167)
            // slide length for internal depth 400 → adjusted 397 → 350
            // expected model: ANTARO_TANDEMBOX_C_350_mm
            BoardCalculationContext context = createTestContext(400, 600, 150);

            calculator.calcDrawers(context);

            List<ComponentDto> components = context.componentList();
            assertEquals(1, components.size());
            ComponentDto component = components.get(0);
            assertEquals("ANTARO_TANDEMBOX_C_350_mm", component.getModel(),
                    "Component model should follow new format MODEL_{height}_{length}_mm");
        }

        @Test
        void calcDrawers_componentModelShouldIncludeHeightVariantForLowDrawer() {
            // frontHeight = 79 → adjusted 69 → N (back 69)
            BoardCalculationContext context = createTestContext(400, 600, 79);

            calculator.calcDrawers(context);

            ComponentDto component = context.componentList().get(0);
            assertEquals("ANTARO_TANDEMBOX_N_350_mm", component.getModel());
        }

        @Test
        void calcDrawers_drawerBoardsShouldHaveCorrectMaterial() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150);

            // Act
            calculator.calcDrawers(context);

            // Assert - only check drawer boards (not front boards)
            List<BoardDto> drawerBoards = context.resultBoardList().stream()
                    .filter(b -> "BASE_DRAWER_NAME".equals(b.getBoardName())
                            || "BACK_DRAWER_NAME".equals(b.getBoardName()))
                    .toList();

            for (BoardDto board : drawerBoards) {
                assertEquals("CHIPBOARD", board.getMaterial(),
                        "Drawer board " + board.getBoardName() + " should be CHIPBOARD");
            }
        }

        @Test
        void calcDrawers_baseBoardShouldHaveCorrectDimensions() {
            // Arrange
            int internalDepth = 400;
            int internalWidth = 600;
            BoardCalculationContext context = createTestContext(internalDepth, internalWidth, 150);

            // Act
            calculator.calcDrawers(context);

            // Assert
            BoardDto baseBoard = context.resultBoardList().stream()
                    .filter(b -> "BASE_DRAWER_NAME".equals(b.getBoardName()))
                    .findFirst()
                    .orElseThrow();

            // BASE_X_OFFSET = 75, BASE_Y_OFFSET = 24
            // drawerSlideLength for depth 400 (adjusted 397) -> 350
            assertAll(
                    () -> assertEquals(internalWidth - 75, baseBoard.getSideX()),
                    () -> assertEquals(350 - 24, baseBoard.getSideY())
            );
        }

        @Test
        void calcDrawers_backBoardShouldHaveCorrectDimensions() {
            // Arrange
            int internalDepth = 400;
            int internalWidth = 600;
            int frontHeight = 150;
            BoardCalculationContext context = createTestContext(internalDepth, internalWidth, frontHeight);

            // Act
            calculator.calcDrawers(context);

            // Assert
            BoardDto backBoard = context.resultBoardList().stream()
                    .filter(b -> "BACK_DRAWER_NAME".equals(b.getBoardName()))
                    .findFirst()
                    .orElseThrow();

            // BACK_X_OFFSET = 87
            assertAll(
                    () -> assertEquals(internalWidth - 87, backBoard.getSideX()),
                    () -> assertEquals(calculator.drawerBackHeight(frontHeight), backBoard.getSideY())
            );
        }

        @Test
        void calcDrawers_drawerBoardsShouldHaveThinBoardThickness() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150);

            // Act
            calculator.calcDrawers(context);

            // Assert - Antaro drawer boards use 16mm (THIN_BOARD_THICKNESS), not front boards
            List<BoardDto> drawerBoards = context.resultBoardList().stream()
                    .filter(b -> "BASE_DRAWER_NAME".equals(b.getBoardName())
                            || "BACK_DRAWER_NAME".equals(b.getBoardName()))
                    .toList();

            for (BoardDto board : drawerBoards) {
                assertEquals(16, board.getBoardThickness(),
                        "Antaro drawer board " + board.getBoardName() + " should use 16mm thickness");
            }
        }
    }
}
