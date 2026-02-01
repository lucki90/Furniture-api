package pl.lucki.furniture_api.domain.board.drawer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.rest.dto.MaterialRequest;
import pl.lucki.furniture_api.domain.rest.dto.request.DrawerFrontDetail;
import pl.lucki.furniture_api.domain.rest.dto.request.DrawerRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

class DrawerFrontAndBoardsStrategyChooserTest {

  private DrawerFrontAndBoardsStrategyChooser strategyChooser;

  @BeforeEach
  void setUp() {
    strategyChooser = new DrawerFrontAndBoardsStrategyChooser();
  }

  @Nested
  class CalcFronts_NullValidation {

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

      // Act & Assert
      BoardServiceException exception = assertThrows(BoardServiceException.class,
          () -> strategyChooser.calcFronts(context));

      assertEquals("DrawerRequest is required for DRAWER front type", exception.getMessage());
    }

    @Test
    void calcFronts_withNullDrawerModel_shouldThrowBoardServiceException() {
      // Arrange
      BoardCalculationContext context = createContextWithNullDrawerModel();

      // Act & Assert
      BoardServiceException exception = assertThrows(BoardServiceException.class,
          () -> strategyChooser.calcFronts(context));

      assertEquals("DrawerModel is required in DrawerRequest", exception.getMessage());
    }
  }

  @Nested
  class CalcFronts_DelegationToCalculator {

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
          () -> assertTrue(result.size() > 0, "Should produce boards for " + drawerModel)
      );
    }

    @Test
    void calcFronts_withAntaro_shouldProduceAntaroBoards() {
      // Arrange
      BoardCalculationContext context = createValidContext(DrawerModelEnum.ANTARO);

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
  class CalcFronts_ComponentGeneration {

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
  class CalcFronts_ResultListReference {

    @Test
    void calcFronts_shouldReturnSameListAsContext() {
      // Arrange
      BoardCalculationContext context = createValidContext(DrawerModelEnum.ANTARO);

      // Act
      List<BoardDto> result = strategyChooser.calcFronts(context);

      // Assert - should return the same list reference
      assertAll(
          () -> assertEquals(context.resultBoardList(), result),
          () -> assertTrue(context.resultBoardList() == result,
              "Should return the same list reference from context")
      );
    }
  }

  private BoardCalculationContext createContextWithoutDrawerRequest() {
    CabinetTypeCalcFormulaInterface boardCalculator = mock(CabinetTypeCalcFormulaInterface.class);
    PriceCatalogFacade priceFacade = mock(PriceCatalogFacade.class);

    MaterialRequest materialRequest = createMaterialRequest();
    CabinetRequest cabinetRequest = CabinetRequest.builder()
        .drawerRequest(null)  // No drawer request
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
        .build();
  }

  private BoardCalculationContext createContextWithNullDrawerModel() {
    CabinetTypeCalcFormulaInterface boardCalculator = mock(CabinetTypeCalcFormulaInterface.class);
    PriceCatalogFacade priceFacade = mock(PriceCatalogFacade.class);

    DrawerRequest drawerRequest = DrawerRequest.builder()
        .drawerModel(null)  // Null drawer model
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
        .build();
  }

  private BoardCalculationContext createValidContext(DrawerModelEnum drawerModel) {
    CabinetTypeCalcFormulaInterface boardCalculator = mock(CabinetTypeCalcFormulaInterface.class);
    when(boardCalculator.internalDepth(any())).thenReturn(400);
    when(boardCalculator.internalWidth(any())).thenReturn(600);
    when(boardCalculator.singleFrontWidth(any(), any(Integer.class))).thenReturn(596);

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
        .build();
  }

  private MaterialRequest createMaterialRequest() {
    return MaterialRequest.builder()
        .boxMaterial(MaterialTypeEnum.CHIPBOARD)
        .boxBoardThickness(18)
        .boxColor("white")
        .boxVeneerColor("oak")
        .frontMaterial(MaterialTypeEnum.MDF)
        .frontBoardThickness(18)
        .frontColor("white")
        .build();
  }
}
