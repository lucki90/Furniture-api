package pl.lucki.furniture_api.domain.board.drawer.calculator;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import lombok.extern.slf4j.Slf4j;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.exception.DrawerCalculationException;
import pl.lucki.furniture_api.domain.board.drawer.model.DrawerComponent;
import pl.lucki.furniture_api.domain.board.front.strategy.DrawerXFrontsStrategy;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.key.ComponentPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

/**
 * Abstract base class for drawer calculators. Provides common functionality for slide length calculation, component
 * creation, and input validation.
 *
 * <p>Subclasses implement the {@link #doCalc(BoardCalculationContext)} method
 * to define specific drawer board calculations.</p>
 */
@Slf4j
public abstract class AbstractDrawerCalc extends DrawerXFrontsStrategy implements DrawerCalcInterface {

  /**
   * Separator used in component model name between drawer type and slide length
   */
  protected static final String COMPONENT_MODEL_SEPARATOR = " | ";

  /**
   * Millimeter unit suffix for display in component model name
   */
  protected static final String MILLIMETER_SUFFIX = " mm";

  /**
   * Offset in mm subtracted from internal depth for slide length calculation
   */
  protected static final int INTERNAL_DEPTH_OFFSET_MM = 3;

  private final NavigableMap<Integer, Integer> slideLengthMap;
  private final int minSlideAdjustedDepth;
  private final DrawerModelEnum drawerModel;

  protected AbstractDrawerCalc(DrawerModelEnum drawerModel,
      NavigableMap<Integer, Integer> slideLengthMap,
      int minSlideAdjustedDepth) {
    this.drawerModel = Objects.requireNonNull(drawerModel, "drawerModel cannot be null");
    Objects.requireNonNull(slideLengthMap, "slideLengthMap cannot be null");
    if (slideLengthMap.isEmpty()) {
      throw new IllegalArgumentException("slideLengthMap cannot be empty");
    }
    this.slideLengthMap = Collections.unmodifiableNavigableMap(new TreeMap<>(slideLengthMap));
    this.minSlideAdjustedDepth = minSlideAdjustedDepth;
  }

  @Override
  public void calcDrawers(BoardCalculationContext context) {
    Objects.requireNonNull(context, "context is null");
    doCalc(context);
  }

  /**
   * Template method - subclasses implement specific calculation logic.
   *
   * @param context the board calculation context
   */
  protected abstract void doCalc(BoardCalculationContext context);

  /**
   * Calculates drawer slide length based on internal depth.
   *
   * @param internalDepth the internal depth of the cabinet in mm
   * @return the appropriate slide length
   * @throws DrawerCalculationException if there is not enough space for the drawer slide
   */
  public int drawerSlideLength(int internalDepth) {
    final int adjustedDepth = internalDepth - INTERNAL_DEPTH_OFFSET_MM;
    if (adjustedDepth < minSlideAdjustedDepth) {
      log.error("Not enough space for drawer slide length: {}", adjustedDepth);
      throw new DrawerCalculationException("Not enough space for drawer slide length: " + adjustedDepth);
    }

    Map.Entry<Integer, Integer> entry = slideLengthMap.ceilingEntry(adjustedDepth);
    if (entry == null) {
      log.error("No slide length found for depth: {}", adjustedDepth);
      throw new DrawerCalculationException("No slide length available for depth: " + adjustedDepth);
    }

    return entry.getValue();
  }

  /**
   * Helper method for processing drawer fronts. Reduces code duplication in subclass implementations.
   *
   * @param context           the board calculation context
   * @param drawerSlideLength the calculated drawer slide length
   * @param frontProcessor    a function that processes each front board
   */
  protected void processDrawerFronts(BoardCalculationContext context,
      int drawerSlideLength,
      BiConsumer<BoardDto, Integer> frontProcessor) {

    List<BoardDto> fronts = calcFronts(context);

    for (BoardDto front : fronts) {
      int singleFrontHeight = front.getSideX();
      frontProcessor.accept(front, singleFrontHeight);
      addComponent(context.componentList(), drawerSlideLength, context.priceCatalogFacade());
    }
  }

  /**
   * Adds a drawer component to the component list.
   *
   * @param componentList      the list to add the component to
   * @param drawerSlideLength  the length of the drawer slide
   * @param priceCatalogFacade the facade for price lookups
   */
  public void addComponent(List<ComponentDto> componentList, int drawerSlideLength,
      PriceCatalogFacade priceCatalogFacade) {
    Objects.requireNonNull(componentList, "componentList cannot be null");
    Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");

    String componentModel = drawerModel.name() + COMPONENT_MODEL_SEPARATOR + drawerSlideLength + MILLIMETER_SUFFIX;

    Optional<PriceEntryDto> drawerSlidePrice = priceCatalogFacade.getPrice(
        new ComponentPriceKey(ComponentCategoryEnum.DRAWER, componentModel));

    componentList.add(DrawerComponent.builder()
        .category(ComponentCategoryEnum.DRAWER.name())
        .model(componentModel)
        .quantity(1)
        .priceEntry(drawerSlidePrice.orElse(null))
        .build());
  }

  /**
   * Validates that drawer back height meets minimum requirements.
   *
   * @param adjustedHeight the calculated height after adjustments
   * @param minHeight      the minimum allowed height
   * @throws DrawerCalculationException if the height is below minimum
   */
  protected void validateBackHeight(int adjustedHeight, int minHeight) {
    if (adjustedHeight < minHeight) {
      log.error("Not enough space for drawer back height: {}", adjustedHeight);
      throw new DrawerCalculationException("Not enough space for drawer back height: " + adjustedHeight);
    }
  }

  /**
   * Safely retrieves a value from a NavigableMap using ceilingEntry.
   *
   * @param map          the map to search
   * @param key          the key to search for
   * @param errorMessage the error message if no entry is found
   * @return the value from the ceiling entry
   * @throws DrawerCalculationException if no entry is found
   */
  protected int getCeilingValue(NavigableMap<Integer, Integer> map, int key, String errorMessage) {
    Map.Entry<Integer, Integer> entry = map.ceilingEntry(key);
    if (entry == null) {
      String logMessage = errorMessage + ": {}";
      log.error(logMessage, key);
      throw new DrawerCalculationException(errorMessage + ": " + key);
    }
    return entry.getValue();
  }

  protected DrawerModelEnum getDrawerModel() {
    return drawerModel;
  }
}
