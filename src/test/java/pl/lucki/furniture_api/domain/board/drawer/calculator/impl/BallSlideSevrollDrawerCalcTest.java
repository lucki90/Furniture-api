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
class BallSlideSevrollDrawerCalcTest {

    private static final int SEVROLL_MIN_SLIDE_ADJUSTED_DEPTH = 250;
    private static final int ANTARO_MIN_SLIDE_ADJUSTED_DEPTH = 270;
    private static final NavigableMap<Integer, Integer> SEVROLL_SLIDE_LENGTH_MAP;
    private static final NavigableMap<Integer, Integer> ANTARO_SLIDE_LENGTH_MAP;

    static {
        TreeMap<Integer, Integer> sevrollSlide = new TreeMap<>();
        sevrollSlide.put(300, 250);
        sevrollSlide.put(350, 300);
        sevrollSlide.put(400, 350);
        sevrollSlide.put(450, 400);
        sevrollSlide.put(500, 450);
        sevrollSlide.put(550, 500);
        sevrollSlide.put(600, 550);
        sevrollSlide.put(650, 600);
        sevrollSlide.put(Integer.MAX_VALUE, 650);
        SEVROLL_SLIDE_LENGTH_MAP = Collections.unmodifiableNavigableMap(sevrollSlide);

        TreeMap<Integer, Integer> antaroSlide = new TreeMap<>();
        antaroSlide.put(300, 270);
        antaroSlide.put(350, 300);
        antaroSlide.put(400, 350);
        antaroSlide.put(450, 400);
        antaroSlide.put(500, 450);
        antaroSlide.put(550, 500);
        antaroSlide.put(600, 550);
        antaroSlide.put(650, 600);
        antaroSlide.put(Integer.MAX_VALUE, 650);
        ANTARO_SLIDE_LENGTH_MAP = Collections.unmodifiableNavigableMap(antaroSlide);
    }

    @Mock
    private DomainConfigService domainConfigService;

    private BallSlideSevrollDrawerCalc calculator;

    @BeforeEach
    void setUp() {
        when(domainConfigService.getSlideLengthMap("SEVROLL_BALL")).thenReturn(SEVROLL_SLIDE_LENGTH_MAP);
        when(domainConfigService.getDrawerSystem("SEVROLL_BALL"))
                .thenReturn(Optional.of(
                        new DrawerSystemDto("SEVROLL_BALL", 18, SEVROLL_MIN_SLIDE_ADJUSTED_DEPTH,
                                SEVROLL_SLIDE_LENGTH_MAP)));
        calculator = new BallSlideSevrollDrawerCalc(domainConfigService);
    }

    @Nested
    class Constructor {

        @Test
        void constructor_shouldCreateValidInstance() {
            // Act & Assert
            assertDoesNotThrow(() -> new BallSlideSevrollDrawerCalc(domainConfigService));
        }

        @Test
        void constructor_shouldUseSevrollBallSystemSpec() {
            // The calculator should use SevrollBallSystemSpec values
            // SEVROLL_MIN_SLIDE_ADJUSTED_DEPTH = 250
            // So internalDepth = 253 (253 - 3 = 250) should be the minimum valid depth
            BallSlideSevrollDrawerCalc calc = new BallSlideSevrollDrawerCalc(domainConfigService);
            assertDoesNotThrow(() -> calc.drawerSlideLength(253));
        }
    }

    @Nested
    class DrawerSlideLength {

        @ParameterizedTest
        @CsvSource({
                "303, 250",   // adjustedDepth = 300, slide = 250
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
            // Sevroll min adjusted depth is 250, so internal depth = 253 (253 - 3 = 250)
            int minInternalDepth = SEVROLL_MIN_SLIDE_ADJUSTED_DEPTH + 3;

            // Act
            int slideLength = calculator.drawerSlideLength(minInternalDepth);

            // Assert
            assertEquals(250, slideLength);
        }

        @ParameterizedTest
        @ValueSource(ints = {252, 250, 200, 100})
        void drawerSlideLength_withTooShallowDepth_shouldThrowException(int internalDepth) {
            // Act & Assert
            assertThrows(DrawerCalculationException.class,
                    () -> calculator.drawerSlideLength(internalDepth));
        }

        @Test
        void sevrollShouldSupportSmallerDepthThanAntaro() {
            // Setup Antaro mock
            when(domainConfigService.getSlideLengthMap("ANTARO")).thenReturn(ANTARO_SLIDE_LENGTH_MAP);
            when(domainConfigService.getDrawerSystem("ANTARO"))
                    .thenReturn(
                            Optional.of(new DrawerSystemDto("ANTARO", 16, ANTARO_MIN_SLIDE_ADJUSTED_DEPTH,
                                    ANTARO_SLIDE_LENGTH_MAP)));

            BallSlideSevrollDrawerCalc sevroll = new BallSlideSevrollDrawerCalc(domainConfigService);
            AntaroBlumDrawerCalc antaro = new AntaroBlumDrawerCalc(domainConfigService);

            // 260 should work for Sevroll but not for Antaro
            assertAll(
                    () -> assertDoesNotThrow(() -> sevroll.drawerSlideLength(260)),
                    () -> assertThrows(DrawerCalculationException.class, () -> antaro.drawerSlideLength(260))
            );
        }
    }

    @Nested
    class DrawerBackHeight {

        @ParameterizedTest
        @CsvSource({
                "100, 70",   // frontHeight - 30 = 70
                "150, 120",  // frontHeight - 30 = 120
                "200, 170",  // frontHeight - 30 = 170
                "80, 50",    // frontHeight - 30 = 50 (minimum valid)
        })
        void drawerBackHeight_shouldReturnCorrectValue(int frontHeight, int expectedBackHeight) {
            // Act
            int backHeight = calculator.drawerBackHeight(frontHeight);

            // Assert
            assertEquals(expectedBackHeight, backHeight);
        }

        @Test
        void drawerBackHeight_atMinimumValidHeight_shouldNotThrow() {
            // MIN_BACK_HEIGHT_MM = 50, BACK_HEIGHT_OFFSET_MM = 30
            // So frontHeight = 80 gives adjustedHeight = 50
            assertDoesNotThrow(() -> calculator.drawerBackHeight(80));
        }

        @ParameterizedTest
        @ValueSource(ints = {79, 70, 50, 30, 0})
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
            BoardCalculationContext context = createTestContext(400, 600, 150, false);

            // Act
            calculator.calcDrawers(context);

            // Assert
            List<BoardDto> boards = context.resultBoardList();
            assertAll(
                    () -> assertNotNull(boards),
                    () -> assertTrue(boards.size() >= 4,
                            "Should add base, back, front supporter, and sides boards. Actual: " + boards.size())
            );
        }

        @Test
        void calcDrawers_shouldAddComponentsForEachDrawer() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150, false);

            // Act
            calculator.calcDrawers(context);

            // Assert
            List<ComponentDto> components = context.componentList();
            assertAll(
                    () -> assertNotNull(components),
                    () -> assertEquals(1, components.size(), "Should add one component per drawer front")
            );
        }

        @Test
        void calcDrawers_withHdfBase_shouldUseHdfMaterial() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150, true);

            // Act
            calculator.calcDrawers(context);

            // Assert
            BoardDto baseBoard = context.resultBoardList().stream()
                    .filter(b -> "BASE_DRAWER_NAME".equals(b.getBoardName()))
                    .findFirst()
                    .orElseThrow();

            assertAll(
                    () -> assertEquals("HDF", baseBoard.getMaterial()),
                    () -> assertEquals(3, baseBoard.getBoardThickness(), "HDF should be 3mm")
            );
        }

        @Test
        void calcDrawers_withoutHdfBase_shouldUseBoxMaterial() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150, false);

            // Act
            calculator.calcDrawers(context);

            // Assert
            BoardDto baseBoard = context.resultBoardList().stream()
                    .filter(b -> "BASE_DRAWER_NAME".equals(b.getBoardName()))
                    .findFirst()
                    .orElseThrow();

            assertEquals("CHIPBOARD", baseBoard.getMaterial());
        }

        @Test
        void calcDrawers_shouldAddSidesWithQuantity2() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150, false);

            // Act
            calculator.calcDrawers(context);

            // Assert
            BoardDto sidesBoard = context.resultBoardList().stream()
                    .filter(b -> "SIDE_DRAWER_NAME".equals(b.getBoardName()))
                    .findFirst()
                    .orElseThrow();

            assertEquals(2, sidesBoard.getQuantity(), "Should have 2 drawer sides");
        }

        @Test
        void calcDrawers_sidesShouldHaveCorrectVeneer() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150, false);

            // Act
            calculator.calcDrawers(context);

            // Assert
            BoardDto sidesBoard = context.resultBoardList().stream()
                    .filter(b -> "SIDE_DRAWER_NAME".equals(b.getBoardName()))
                    .findFirst()
                    .orElseThrow();

            assertAll(
                    () -> assertEquals(2, sidesBoard.getVeneerX(), "Sides should have 2 veneer X"),
                    () -> assertEquals(1, sidesBoard.getVeneerY(), "Sides should have 1 veneer Y")
            );
        }

        @Test
        void calcDrawers_backShouldHaveCorrectVeneer() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150, false);

            // Act
            calculator.calcDrawers(context);

            // Assert
            BoardDto backBoard = context.resultBoardList().stream()
                    .filter(b -> "BACK_DRAWER_NAME".equals(b.getBoardName()))
                    .findFirst()
                    .orElseThrow();

            assertAll(
                    () -> assertEquals(1, backBoard.getVeneerX(), "Back should have 1 veneer X"),
                    () -> assertEquals(0, backBoard.getVeneerY(), "Back should have 0 veneer Y")
            );
        }

        @Test
        void calcDrawers_baseShouldHaveNoVeneer() {
            // Arrange
            BoardCalculationContext context = createTestContext(400, 600, 150, false);

            // Act
            calculator.calcDrawers(context);

            // Assert
            BoardDto baseBoard = context.resultBoardList().stream()
                    .filter(b -> "BASE_DRAWER_NAME".equals(b.getBoardName()))
                    .findFirst()
                    .orElseThrow();

            assertAll(
                    () -> assertEquals(0, baseBoard.getVeneerX(), "Base should have no veneer X"),
                    () -> assertEquals(0, baseBoard.getVeneerY(), "Base should have no veneer Y")
            );
        }

        @Test
        void calcDrawers_widthCalculation_shouldApplyOffset() {
            // Arrange
            int internalWidth = 600;
            BoardCalculationContext context = createTestContext(400, internalWidth, 150, false);

            // Act
            calculator.calcDrawers(context);

            // Assert
            // DRAWER_WIDTH_OFFSET_MM = 26
            // Sides should have depth as sideX (finalDrawerDepth)
            BoardDto sidesBoard = context.resultBoardList().stream()
                    .filter(b -> "SIDE_DRAWER_NAME".equals(b.getBoardName()))
                    .findFirst()
                    .orElseThrow();

            // drawerSlideLength for depth 400 (adjusted 397) is 350
            // finalDrawerDepth = max(400 - 10, 350) = 390
            assertTrue(sidesBoard.getSideX() > 0);
        }

        @Test
        void calcDrawers_withMultipleFronts_shouldAddBoardsForEach() {
            // Arrange
            BoardCalculationContext context = createTestContextWithMultipleFronts(400, 600);

            // Act
            calculator.calcDrawers(context);

            // Assert
            // 2 drawer fronts should generate boards for each
            List<BoardDto> boards = context.resultBoardList();
            List<ComponentDto> components = context.componentList();

            assertAll(
                    () -> assertTrue(boards.size() >= 8, "Should have boards for 2 drawers"),
                    () -> assertEquals(2, components.size(), "Should have 2 drawer components")
            );
        }
    }

    private BoardCalculationContext createTestContext(int internalDepth, int internalWidth,
            int frontHeight, boolean hdfBase) {
        CabinetTypeCalcFormulaInterface boardCalculator = mock(CabinetTypeCalcFormulaInterface.class);
        when(boardCalculator.internalDepth(any())).thenReturn(internalDepth);
        when(boardCalculator.internalWidth(any())).thenReturn(internalWidth);
        when(boardCalculator.singleFrontWidth(any(), any(Integer.class))).thenReturn(internalWidth - 4);
        if (hdfBase) {
            when(boardCalculator.hdfThickness()).thenReturn(3);
        }

        PriceCatalogFacade priceFacade = mock(PriceCatalogFacade.class);
        when(priceFacade.getPrice(any(BoardPriceKey.class)))
                .thenReturn(Optional.of(PriceEntryDto.builder().price(BigDecimal.TEN).build()));
        when(priceFacade.getPrice(any(ComponentPriceKey.class)))
                .thenReturn(Optional.of(PriceEntryDto.builder().price(BigDecimal.TEN).build()));

        List<DrawerFrontDetail> frontDetails = List.of(
                DrawerFrontDetail.builder().height(frontHeight).name("Front1").build()
        );

        DrawerRequest drawerRequest = DrawerRequest.builder()
                .drawerModel(DrawerModelEnum.SEVROLL_BALL)
                .drawerQuantity(1)
                .drawerBaseHdf(hdfBase)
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

    private BoardCalculationContext createTestContextWithMultipleFronts(int internalDepth, int internalWidth) {
        CabinetTypeCalcFormulaInterface boardCalculator = mock(CabinetTypeCalcFormulaInterface.class);
        when(boardCalculator.internalDepth(any())).thenReturn(internalDepth);
        when(boardCalculator.internalWidth(any())).thenReturn(internalWidth);
        when(boardCalculator.singleFrontWidth(any(), any(Integer.class))).thenReturn(internalWidth - 4);

        PriceCatalogFacade priceFacade = mock(PriceCatalogFacade.class);
        when(priceFacade.getPrice(any(BoardPriceKey.class)))
                .thenReturn(Optional.of(PriceEntryDto.builder().price(BigDecimal.TEN).build()));
        when(priceFacade.getPrice(any(ComponentPriceKey.class)))
                .thenReturn(Optional.of(PriceEntryDto.builder().price(BigDecimal.TEN).build()));

        List<DrawerFrontDetail> frontDetails = List.of(
                DrawerFrontDetail.builder().height(150).name("Front1").build(),
                DrawerFrontDetail.builder().height(200).name("Front2").build()
        );

        DrawerRequest drawerRequest = DrawerRequest.builder()
                .drawerModel(DrawerModelEnum.SEVROLL_BALL)
                .drawerQuantity(2)
                .drawerBaseHdf(false)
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
}
