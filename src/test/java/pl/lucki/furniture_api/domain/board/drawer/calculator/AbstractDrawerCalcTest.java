package pl.lucki.furniture_api.domain.board.drawer.calculator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.exception.DrawerCalculationException;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

class AbstractDrawerCalcTest {

    private static final int MIN_SLIDE_ADJUSTED_DEPTH = 250;
    private static final NavigableMap<Integer, Integer> TEST_SLIDE_LENGTH_MAP;

    static {
        TreeMap<Integer, Integer> slide = new TreeMap<>();
        slide.put(300, 250);
        slide.put(350, 300);
        slide.put(400, 350);
        slide.put(450, 400);
        slide.put(Integer.MAX_VALUE, 450);
        TEST_SLIDE_LENGTH_MAP = Collections.unmodifiableNavigableMap(slide);
    }

    private TestableDrawerCalc drawerCalc;

    @BeforeEach
    void setUp() {
        drawerCalc = new TestableDrawerCalc(
                DrawerModelEnum.SEVROLL_BALL,
                TEST_SLIDE_LENGTH_MAP,
                MIN_SLIDE_ADJUSTED_DEPTH
        );
    }

    /**
     * Concrete implementation of AbstractDrawerCalc for testing purposes.
     */
    private static class TestableDrawerCalc extends AbstractDrawerCalc {

        private int doCalcCallCount = 0;

        protected TestableDrawerCalc(DrawerModelEnum drawerModel,
                NavigableMap<Integer, Integer> slideLengthMap,
                int minSlideAdjustedDepth) {
            super(drawerModel, slideLengthMap, minSlideAdjustedDepth);
        }

        @Override
        protected void doCalc(BoardCalculationContext context) {
            doCalcCallCount++;
        }

        @Override
        protected void doCalcBoardsForFrontHeight(BoardCalculationContext context, int frontHeight) {
            // no-op for testing
        }

        int getDoCalcCallCount() {
            return doCalcCallCount;
        }

        // Expose protected methods for testing
        void callValidateBackHeight(int adjustedHeight) {
            validateBackHeight(adjustedHeight, 50);
        }

        int callGetCeilingValue(NavigableMap<Integer, Integer> map, String errorMessage) {
            return getCeilingValue(map, 150, errorMessage);
        }

        DrawerModelEnum callGetDrawerModel() {
            return getDrawerModel();
        }
    }

    @Nested
    class ConstructorValidation {

        @Test
        void constructor_withNullDrawerModel_shouldThrowNPE() {
            // Act & Assert
            assertThrows(NullPointerException.class,
                    () -> new TestableDrawerCalc(null, TEST_SLIDE_LENGTH_MAP, MIN_SLIDE_ADJUSTED_DEPTH),
                    "Should throw NPE for null drawerModel");
        }

        @Test
        void constructor_withNullSlideLengthMap_shouldThrowNPE() {
            // Act & Assert
            assertThrows(NullPointerException.class,
                    () -> new TestableDrawerCalc(DrawerModelEnum.SEVROLL_BALL, null, MIN_SLIDE_ADJUSTED_DEPTH),
                    "Should throw NPE for null slideLengthMap");
        }

        @Test
        void constructor_withEmptySlideLengthMap_shouldThrowDrawerCalculationException() {
            // Arrange
            NavigableMap<Integer, Integer> emptyMap = new TreeMap<>();

            // Act & Assert
            DrawerCalculationException exception = assertThrows(DrawerCalculationException.class,
                    () -> new TestableDrawerCalc(DrawerModelEnum.SEVROLL_BALL, emptyMap, MIN_SLIDE_ADJUSTED_DEPTH));
            assertEquals("ex.validation.drawer.slide.length.map.empty", exception.getCode());
            assertEquals("slideLengthMap cannot be empty", exception.getLogMessage());
        }

        @Test
        void constructor_withValidParams_shouldCreateInstance() {
            // Act & Assert
            assertDoesNotThrow(() -> new TestableDrawerCalc(
                    DrawerModelEnum.ANTARO_TANDEMBOX,
                    TEST_SLIDE_LENGTH_MAP,
                    MIN_SLIDE_ADJUSTED_DEPTH
            ));
        }
    }

    @Nested
    class CalcDrawers {

        @Test
        void calcDrawers_withNullContext_shouldThrowNPE() {
            // Act & Assert
            assertThrows(NullPointerException.class,
                    () -> drawerCalc.calcDrawers(null),
                    "Should throw NPE for null context");
        }

        @Test
        void calcDrawers_withValidContext_shouldCallDoCalc() {
            // Arrange
            BoardCalculationContext context = mock(BoardCalculationContext.class);

            // Act
            drawerCalc.calcDrawers(context);

            // Assert
            assertEquals(1, drawerCalc.getDoCalcCallCount(), "doCalc should be called once");
        }
    }

    @Nested
    class DrawerSlideLength {

        @ParameterizedTest
        @CsvSource({
                "303, 250",   // adjustedDepth = 300 (303-3), ceiling gives 250
                "353, 300",   // adjustedDepth = 350 (353-3), ceiling gives 300
                "403, 350",   // adjustedDepth = 400 (403-3), ceiling gives 350
                "453, 400",   // adjustedDepth = 450 (453-3), ceiling gives 400
                "503, 450",   // adjustedDepth = 500 (503-3), ceiling gives 450 (MAX_VALUE)
                "700, 450",   // adjustedDepth = 697 (700-3), ceiling gives 450 (MAX_VALUE)
        })
        void drawerSlideLength_withValidDepth_shouldReturnCorrectLength(int internalDepth, int expectedSlide) {
            // Act
            int slideLength = drawerCalc.drawerSlideLength(internalDepth);

            // Assert
            assertEquals(expectedSlide, slideLength);
        }

        @ParameterizedTest
        @ValueSource(ints = {250, 252, 200, 100, 0})
        void drawerSlideLength_withTooShallowDepth_shouldThrowException(int internalDepth) {
            // Act & Assert
            DrawerCalculationException exception = assertThrows(DrawerCalculationException.class,
                    () -> drawerCalc.drawerSlideLength(internalDepth));

            assertThat(exception.getCode()).isEqualTo("ex.calculation.drawer.slide.depth.too.small");
            assertThat(exception.getLogMessage()).contains("Not enough space");
            // adjustedDepth = internalDepth - 3, minSlideAdjustedDepth = 250
            // So 253 is minimum valid (253-3=250)
        }

        @Test
        void drawerSlideLength_atExactMinimumDepth_shouldReturnSlide() {
            // adjustedDepth = 253 - 3 = 250 which equals MIN_SLIDE_ADJUSTED_DEPTH
            // Act
            int slideLength = drawerCalc.drawerSlideLength(253);

            // Assert - should find ceiling entry for 250, which maps to 250
            assertEquals(250, slideLength);
        }
    }

    @Nested
    class AddComponent {

        @Test
        void addComponent_withValidParams_shouldAddToList() {
            // Arrange
            List<ComponentDto> componentList = new ArrayList<>();
            PriceCatalogFacade priceFacade = mock(PriceCatalogFacade.class);
            ComponentCatalogService componentCatalogService = mock(ComponentCatalogService.class);
            when(priceFacade.getPrice(any(ComponentPriceKey.class)))
                    .thenReturn(Optional.of(PriceEntryDto.builder().build()));

            BoardCalculationContext context = BoardCalculationContext.builder()
                    .cabinetRequest(mock(CabinetRequest.class))
                    .resultBoardList(new ArrayList<>())
                    .componentList(componentList)
                    .priceCatalogFacade(priceFacade)
                    .boardCalculator(mock(CabinetTypeCalcFormulaInterface.class))
                    .componentCatalogService(componentCatalogService)
                    .build();

            // Act
            drawerCalc.addComponent(context, 300);

            // Assert
            assertAll(
                    () -> assertEquals(1, componentList.size(), "Should add one component"),
                    () -> assertEquals("SEVROLL_BALL_300_mm", componentList.get(0).getModel(),
                            "Component model should contain drawer type and slide length"),
                    () -> assertEquals(1, componentList.get(0).getQuantity(), "Quantity should be 1")
            );
        }

        @Test
        void addComponent_shouldLookupPriceFromCatalog() {
            // Arrange
            List<ComponentDto> componentList = new ArrayList<>();
            PriceCatalogFacade priceFacade = mock(PriceCatalogFacade.class);
            ComponentCatalogService componentCatalogService = mock(ComponentCatalogService.class);
            when(priceFacade.getPrice(any(ComponentPriceKey.class))).thenReturn(Optional.empty());

            BoardCalculationContext context = BoardCalculationContext.builder()
                    .cabinetRequest(mock(CabinetRequest.class))
                    .resultBoardList(new ArrayList<>())
                    .componentList(componentList)
                    .priceCatalogFacade(priceFacade)
                    .boardCalculator(mock(CabinetTypeCalcFormulaInterface.class))
                    .componentCatalogService(componentCatalogService)
                    .build();

            // Act
            drawerCalc.addComponent(context, 300);

            // Assert
            verify(priceFacade).getPrice(any(ComponentPriceKey.class));
        }

        @Test
        void addComponent_withNullContext_shouldThrowNPE() {
            // Act & Assert
            assertThrows(NullPointerException.class,
                    () -> drawerCalc.addComponent(null, 300));
        }
    }

    @Nested
    class ValidateBackHeight {

        @Test
        void validateBackHeight_withValidHeight_shouldNotThrow() {
            // Act & Assert
            assertDoesNotThrow(() -> drawerCalc.callValidateBackHeight(100));
        }

        @Test
        void validateBackHeight_atExactMinimum_shouldNotThrow() {
            // Act & Assert
            assertDoesNotThrow(() -> drawerCalc.callValidateBackHeight(50));
        }

        @Test
        void validateBackHeight_belowMinimum_shouldThrowException() {
            // Act & Assert
            DrawerCalculationException exception = assertThrows(DrawerCalculationException.class,
                    () -> drawerCalc.callValidateBackHeight(49));

            assertThat(exception.getCode()).isEqualTo("ex.calculation.drawer.back.height.too.small");
            assertThat(exception.getLogMessage()).contains("Not enough space");
        }
    }

    @Nested
    class GetCeilingValue {

        @Test
        void getCeilingValue_withExistingEntry_shouldReturnValue() {
            // Arrange
            NavigableMap<Integer, Integer> testMap = new TreeMap<>();
            testMap.put(100, 10);
            testMap.put(200, 20);

            // Act
            int result = drawerCalc.callGetCeilingValue(testMap, "Test error");

            // Assert
            assertEquals(20, result);
        }

        @Test
        void getCeilingValue_withNoEntry_shouldThrowException() {
            // Arrange
            NavigableMap<Integer, Integer> testMap = new TreeMap<>();
            testMap.put(100, 10);

            // Act & Assert
            DrawerCalculationException exception = assertThrows(DrawerCalculationException.class,
                    () -> drawerCalc.callGetCeilingValue(testMap, "No entry found"));

            assertThat(exception.getCode()).isEqualTo("ex.calculation.drawer.value.not.found");
            assertThat(exception.getLogMessage()).isEqualTo("No entry found: 150");
        }
    }

    @Nested
    class GetDrawerModel {

        @Test
        void getDrawerModel_shouldReturnConfiguredModel() {
            // Arrange
            TestableDrawerCalc antaro = new TestableDrawerCalc(
                    DrawerModelEnum.ANTARO_TANDEMBOX, TEST_SLIDE_LENGTH_MAP, MIN_SLIDE_ADJUSTED_DEPTH);

            // Act & Assert
            assertEquals(DrawerModelEnum.ANTARO_TANDEMBOX, antaro.callGetDrawerModel());
        }
    }
}
