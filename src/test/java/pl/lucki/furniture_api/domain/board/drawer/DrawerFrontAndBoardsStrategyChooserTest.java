package pl.lucki.furniture_api.domain.board.drawer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerFrontDetail;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcFactory;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

class DrawerFrontAndBoardsStrategyChooserTest {

    private DrawerFrontAndBoardsStrategyChooser strategyChooser;
    private DrawerCalcFactory drawerCalcFactory;

    @BeforeEach
    void setUp() {
        strategyChooser = new DrawerFrontAndBoardsStrategyChooser();

        // Create mock DomainConfigService for DrawerCalcFactory
        DomainConfigService domainConfigService = mock(DomainConfigService.class);

        // Setup slide length maps for both drawer systems
        NavigableMap<Integer, Integer> antaroSlideMap = new TreeMap<>();
        antaroSlideMap.put(301, 270);
        antaroSlideMap.put(351, 300);
        antaroSlideMap.put(421, 350);
        antaroSlideMap.put(471, 400);
        antaroSlideMap.put(521, 450);
        antaroSlideMap.put(571, 500);
        antaroSlideMap.put(621, 550);
        antaroSlideMap.put(Integer.MAX_VALUE, 650);

        NavigableMap<Integer, Integer> sevrollSlideMap = new TreeMap<>();
        sevrollSlideMap.put(300, 250);
        sevrollSlideMap.put(350, 300);
        sevrollSlideMap.put(400, 350);
        sevrollSlideMap.put(450, 400);
        sevrollSlideMap.put(500, 450);
        sevrollSlideMap.put(550, 500);
        sevrollSlideMap.put(600, 550);
        sevrollSlideMap.put(Integer.MAX_VALUE, 650);

        when(domainConfigService.getSlideLengthMap("ANTARO")).thenReturn(antaroSlideMap);
        when(domainConfigService.getSlideLengthMap("SEVROLL_BALL")).thenReturn(sevrollSlideMap);

        DomainConfigService.DrawerSystemDto antaroSystem =
                new DomainConfigService.DrawerSystemDto("ANTARO", 16, 270, antaroSlideMap);
        DomainConfigService.DrawerSystemDto sevrollSystem =
                new DomainConfigService.DrawerSystemDto("SEVROLL_BALL", 18, 250, sevrollSlideMap);

        when(domainConfigService.getDrawerSystem("ANTARO")).thenReturn(Optional.of(antaroSystem));
        when(domainConfigService.getDrawerSystem("SEVROLL_BALL")).thenReturn(Optional.of(sevrollSystem));

        drawerCalcFactory = new DrawerCalcFactory(domainConfigService);
    }

    @Nested
    class CalcFrontsNullValidation {

        @Test
        void calcFronts_withNullContext_shouldThrowNPE() {
            // Act & Assert
            assertThrows(NullPointerException.class,
                    () -> strategyChooser.calcFronts(null),
                    "Should throw NPE for null context");
        }

        @Test
        void calcFronts_withNullDrawerRequest_shouldThrowBoardServiceException() {
            // Arrange
            BoardCalculationContext context = createContextWithoutDrawerRequest();

            // Act
            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> strategyChooser.calcFronts(context));

            // Assert
            assertThat(exception.getCode()).isEqualTo("ex.drawer.request.required");
            assertThat(exception.getLogMessage())
                    .contains("DrawerRequest is required for DRAWER front type")
                    .contains("cabinetType: null");
        }

        @Test
        void calcFronts_withNullDrawerModel_shouldThrowBoardServiceException() {
            // Arrange
            BoardCalculationContext context = createContextWithNullDrawerModel();

            // Act
            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> strategyChooser.calcFronts(context));

            // Assert
            assertThat(exception.getCode()).isEqualTo("ex.drawer.model.required");
            assertThat(exception.getLogMessage()).contains("DrawerModel is required in DrawerRequest");
        }
    }

    @Nested
    class CalcFrontsDelegationToCalculator {

        @ParameterizedTest
        @EnumSource(DrawerModelEnum.class)
        void calcFronts_shouldDelegateToCorrectCalculator(DrawerModelEnum drawerModel) {
            // Arrange
            BoardCalculationContext context = createValidContext(drawerModel);

            // Act
            List<BoardDto> result = strategyChooser.calcFronts(context);

            // Assert
            assertAll(
                    () -> assertNotNull(result, "Result should not be null"),
                    () -> assertThat(result).isNotEmpty()
            );
        }

        @Test
        void calcFronts_withAntaro_shouldProduceAntaroBoards() {
            // Arrange
            BoardCalculationContext context = createValidContext(DrawerModelEnum.ANTARO_TANDEMBOX);

            // Act
            List<BoardDto> result = strategyChooser.calcFronts(context);

            // Assert - Antaro produces base and back boards with 16mm thickness
            boolean hasBaseboard = result.stream()
                    .anyMatch(b -> "BASE_DRAWER_NAME".equals(b.getBoardName()));
            boolean hasBackBoard = result.stream()
                    .anyMatch(b -> "BACK_DRAWER_NAME".equals(b.getBoardName()));

            assertAll(
                    () -> assertTrue(hasBaseboard, "Should have drawer base board"),
                    () -> assertTrue(hasBackBoard, "Should have drawer back board")
            );
        }

        @Test
        void calcFronts_withSevrollBall_shouldProduceSevrollBoards() {
            // Arrange
            BoardCalculationContext context = createValidContext(DrawerModelEnum.SEVROLL_BALL);

            // Act
            List<BoardDto> result = strategyChooser.calcFronts(context);

            // Assert - Sevroll produces base, back, front supporter, and sides boards
            boolean hasBaseboard = result.stream()
                    .anyMatch(b -> "BASE_DRAWER_NAME".equals(b.getBoardName()));
            boolean hasBackBoard = result.stream()
                    .anyMatch(b -> "BACK_DRAWER_NAME".equals(b.getBoardName()));
            boolean hasSidesBoard = result.stream()
                    .anyMatch(b -> "SIDE_DRAWER_NAME".equals(b.getBoardName()));

            assertAll(
                    () -> assertTrue(hasBaseboard, "Should have drawer base board"),
                    () -> assertTrue(hasBackBoard, "Should have drawer back board"),
                    () -> assertTrue(hasSidesBoard, "Should have drawer sides board")
            );
        }
    }

    @Nested
    class CalcFrontsComponentGeneration {

        @ParameterizedTest
        @EnumSource(DrawerModelEnum.class)
        void calcFronts_shouldAddComponentsToContext(DrawerModelEnum drawerModel) {
            // Arrange
            BoardCalculationContext context = createValidContext(drawerModel);

            // Act
            strategyChooser.calcFronts(context);

            // Assert
            List<ComponentDto> components = context.componentList();
            assertAll(
                    () -> assertNotNull(components),
                    () -> assertEquals(1, components.size(), "Should add one drawer component")
            );
        }

        @Test
        void calcFronts_componentShouldHaveCorrectModel() {
            // Arrange
            BoardCalculationContext context = createValidContext(DrawerModelEnum.SEVROLL_BALL);

            // Act
            strategyChooser.calcFronts(context);

            // Assert
            ComponentDto component = context.componentList().get(0);
            assertTrue(component.getModel().startsWith("SEVROLL_BALL"),
                    "Component model should start with drawer model name");
        }
    }

    @Nested
    class CalcFrontsResultListReference {

        @Test
        void calcFronts_shouldReturnSameListAsContext() {
            // Arrange
            BoardCalculationContext context = createValidContext(DrawerModelEnum.ANTARO_TANDEMBOX);

            // Act
            List<BoardDto> result = strategyChooser.calcFronts(context);

            // Assert - should return the same list reference
            assertAll(
                    () -> assertEquals(context.resultBoardList(), result),
                    () -> assertSame(context.resultBoardList(), result,
                            "Should return the same list reference from context")
            );
        }
    }

    private BoardCalculationContext createContextWithoutDrawerRequest() {
        CabinetTypeCalcFormulaInterface boardCalculator = mock(CabinetTypeCalcFormulaInterface.class);
        PriceCatalogFacade priceFacade = mock(PriceCatalogFacade.class);

        MaterialRequest materialRequest = createMaterialRequest();
        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .drawerRequest(null)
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
                .drawerCalcFactory(drawerCalcFactory)
                .componentCatalogService(mock(ComponentCatalogService.class))
                .build();
    }

    private BoardCalculationContext createContextWithNullDrawerModel() {
        CabinetTypeCalcFormulaInterface boardCalculator = mock(CabinetTypeCalcFormulaInterface.class);
        PriceCatalogFacade priceFacade = mock(PriceCatalogFacade.class);

        DrawerRequest drawerRequest = DrawerRequest.builder()
                .drawerModel(null)
                .drawerQuantity(1)
                .build();

        MaterialRequest materialRequest = createMaterialRequest();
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
                .drawerCalcFactory(drawerCalcFactory)
                .componentCatalogService(mock(ComponentCatalogService.class))
                .build();
    }

    private BoardCalculationContext createValidContext(DrawerModelEnum drawerModel) {
        CabinetTypeCalcFormulaInterface boardCalculator = mock(CabinetTypeCalcFormulaInterface.class);
        when(boardCalculator.internalDepth(any())).thenReturn(400);
        when(boardCalculator.internalWidth(any())).thenReturn(600);
        when(boardCalculator.singleFrontWidth(any(), any(Integer.class))).thenReturn(596);
        when(boardCalculator.antaroTandemboxDrawerThickness()).thenReturn(16);
        when(boardCalculator.ballSlideSevrollDrawerThickness()).thenReturn(18);

        PriceCatalogFacade priceFacade = mock(PriceCatalogFacade.class);
        when(priceFacade.getPrice(any(BoardPriceKey.class)))
                .thenReturn(Optional.of(PriceEntryDto.builder().price(BigDecimal.TEN).build()));
        when(priceFacade.getPrice(any(ComponentPriceKey.class)))
                .thenReturn(Optional.of(PriceEntryDto.builder().price(BigDecimal.TEN).build()));

        List<DrawerFrontDetail> frontDetails = List.of(
                DrawerFrontDetail.builder().height(150).name("Front1").build()
        );

        DrawerRequest drawerRequest = DrawerRequest.builder()
                .drawerModel(drawerModel)
                .drawerQuantity(1)
                .drawerBaseHdf(false)
                .drawerFrontDetails(frontDetails)
                .build();

        MaterialRequest materialRequest = createMaterialRequest();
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
                .drawerCalcFactory(drawerCalcFactory)
                .componentCatalogService(mock(ComponentCatalogService.class))
                .build();
    }

    private MaterialRequest createMaterialRequest() {
        return MaterialRequest.builder()
                .boxMaterial("CHIPBOARD")
                .boxBoardThickness(18)
                .boxColor("WHITE")
                .boxVeneerColor("oak")
                .frontMaterial("MDF")
                .frontBoardThickness(18)
                .frontColor("WHITE")
                .build();
    }
    }
