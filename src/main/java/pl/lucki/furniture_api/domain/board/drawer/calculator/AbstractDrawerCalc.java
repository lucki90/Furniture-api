package pl.lucki.furniture_api.domain.board.drawer.calculator;

import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.THIN_BOARD_THICKNESS;

import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import lombok.extern.slf4j.Slf4j;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.exception.DrawerCalculationException;
import pl.lucki.furniture_api.domain.board.drawer.model.DrawerComponent;
import pl.lucki.furniture_api.domain.board.front.strategy.DrawerXFrontsStrategy;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

/**
 * Abstract base class for drawer calculators. Provides common functionality for slide length
 * calculation, component creation, and input validation.
 */
@Slf4j
public abstract class AbstractDrawerCalc extends DrawerXFrontsStrategy implements DrawerCalcInterface {

  protected static final String PIPE = " | ";
  protected static final String MM = " mm";
  protected static final int INTERNAL_DEPTH_OFFSET = 3;

  private final NavigableMap<Integer, Integer> slideLengthMap;
  private final int minSlideAdjustedDepth;
  private final DrawerModelEnum drawerModel;

  protected AbstractDrawerCalc(DrawerModelEnum drawerModel,
      NavigableMap<Integer, Integer> slideLengthMap,
      int minSlideAdjustedDepth) {
    this.drawerModel = Objects.requireNonNull(drawerModel, "drawerModel is null");
    this.slideLengthMap = Collections.unmodifiableNavigableMap(new TreeMap<>(slideLengthMap));
    this.minSlideAdjustedDepth = minSlideAdjustedDepth;
  }

  @Override
  public void calcDrawers(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList,
      PriceCatalogFacade priceCatalogFacade,
      CabinetTypeCalcFormulaInterface boardCalculator) {

    validateInputs(cabinetRequest, resultBoardList, componentList, boardCalculator);
    doCalc(cabinetRequest, resultBoardList, componentList, priceCatalogFacade, boardCalculator);
  }

  /**
   * Template method - subclasses implement specific calculation logic.
   */
  protected abstract void doCalc(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList,
      PriceCatalogFacade priceCatalogFacade,
      CabinetTypeCalcFormulaInterface boardCalculator);

  /**
   * Calculates drawer slide length based on internal depth.
   */
  public int drawerSlideLength(int internalDepth) {
    final int adjustedDepth = internalDepth - INTERNAL_DEPTH_OFFSET;
    if (adjustedDepth < minSlideAdjustedDepth) {
      log.error("Not enough space for drawer slide length: {}", adjustedDepth);
      throw new DrawerCalculationException("Not enough space for drawer slide length: " + adjustedDepth);
    }
    return slideLengthMap.ceilingEntry(adjustedDepth).getValue();
  }

  /**
   * Adds drawer component to the component list.
   */
  public void addComponent(List<ComponentDto> componentList, int drawerSlideLength,
      PriceCatalogFacade priceCatalogFacade) {

    Optional<PriceEntryDto> drawerSlidePrice = priceCatalogFacade.getPrice(
        new ComponentPriceKey(ComponentCategoryEnum.DRAWER,
            drawerModel.name() + PIPE + drawerSlideLength + MM));

    componentList.add(DrawerComponent.builder()
        .category(ComponentCategoryEnum.DRAWER.name())
        .model(drawerModel.name() + PIPE + drawerSlideLength + MM)
        .quantity(1)
        .priceEntry(drawerSlidePrice.orElse(null))
        .build());
  }

  /**
   * Validates that drawer back height meets minimum requirements.
   */
  protected void validateBackHeight(int adjustedHeight, int minHeight) {
    if (adjustedHeight < minHeight) {
      log.error("Not enough space for drawer back height: {}", adjustedHeight);
      throw new DrawerCalculationException("Not enough space for drawer back height: " + adjustedHeight);
    }
  }

  private void validateInputs(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList,
      CabinetTypeCalcFormulaInterface boardCalculator) {
    Objects.requireNonNull(cabinetRequest, "cabinetRequest is null");
    Objects.requireNonNull(resultBoardList, "resultBoardList is null");
    Objects.requireNonNull(componentList, "componentList is null");
    Objects.requireNonNull(boardCalculator, "boardCalculator is null");
  }

  protected DrawerModelEnum getDrawerModel() {
    return drawerModel;
  }
}
