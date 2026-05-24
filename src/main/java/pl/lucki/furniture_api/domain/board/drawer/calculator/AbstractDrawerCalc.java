package pl.lucki.furniture_api.domain.board.drawer.calculator;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.ObjIntConsumer;
import lombok.extern.slf4j.Slf4j;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.exception.DrawerCalculationException;
import pl.lucki.furniture_api.domain.board.drawer.model.DrawerComponent;
import pl.lucki.furniture_api.domain.board.front.strategy.DrawerXFrontsStrategy;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;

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
    protected static final String COMPONENT_MODEL_SEPARATOR = "_";

    /**
     * Millimeter unit suffix for display in component model name
     */
    protected static final String MILLIMETER_SUFFIX = "mm";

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
            throw new DrawerCalculationException(
                    "ex.validation.drawer.slide.length.map.empty",
                    "slideLengthMap cannot be empty");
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
            log.warn("Not enough space for drawer slide length: {}", adjustedDepth);
            throw new DrawerCalculationException(
                    "ex.calculation.drawer.slide.depth.too.small",
                    "Not enough space for drawer slide length: " + adjustedDepth,
                    Map.of(
                            "actualDepth", String.valueOf(adjustedDepth),
                            "minimumDepth", String.valueOf(minSlideAdjustedDepth)
                    ), true);
        }

        Map.Entry<Integer, Integer> entry = slideLengthMap.ceilingEntry(adjustedDepth);
        if (entry == null) {
            log.warn("No slide length found for depth: {}", adjustedDepth);
            throw new DrawerCalculationException(
                    "ex.calculation.drawer.slide.length.not.found",
                    "No slide length available for depth: " + adjustedDepth,
                    Map.of("actualDepth", String.valueOf(adjustedDepth)), true);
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
            ObjIntConsumer<BoardDto> frontProcessor) {

        List<BoardDto> fronts = calcFronts(context);

        for (BoardDto front : fronts) {
            int singleFrontHeight = front.getSideX();
            frontProcessor.accept(front, singleFrontHeight);
            addComponent(context, drawerSlideLength, getComponentVariant(singleFrontHeight));
        }
    }

    /**
     * Calculates internal drawer boards and slide components for a precomputed list of drawer front heights. Used by
     * special front strategies such as BASE_CARGO, where the visible outer front is not identical to the internal
     * drawer front boards.
     */
    public void calcInternalDrawersForFrontHeights(BoardCalculationContext context, List<Integer> frontHeights) {
        Objects.requireNonNull(context, "context cannot be null");
        Objects.requireNonNull(frontHeights, "frontHeights cannot be null");

        int drawerSlideLength = drawerSlideLength(context.boardCalculator().internalDepth(context.cabinetRequest()));
        for (Integer frontHeight : frontHeights) {
            if (frontHeight == null) {
                continue;
            }
            doCalcBoardsForFrontHeight(context, frontHeight);
            addComponent(context, drawerSlideLength, getComponentVariant(frontHeight));
        }
    }

    /**
     * Hook for subclasses to provide a "variant" token (e.g. height type N/M/K/C/D for Antaro Tandembox) used in the
     * generated component model name. Default returns {@code null} — no variant token, legacy format
     * {@code "{MODEL}_{length}_mm"}. When non-null, format becomes {@code "{MODEL}_{variant}_{length}_mm"} (e.g.
     * {@code "ANTARO_TANDEMBOX_N_300_mm"}).
     *
     * @param frontHeight front height of the drawer in mm
     * @return variant token or {@code null}
     */
    protected String getComponentVariant(int frontHeight) {
        return null;
    }

    /**
     * Adds a drawer component to the component list. Backward-compatible variant without explicit variant token.
     *
     * @param context           the board calculation context
     * @param drawerSlideLength the length of the drawer slide
     */
    public void addComponent(BoardCalculationContext context, int drawerSlideLength) {
        addComponent(context, drawerSlideLength, null);
    }

    /**
     * Adds a drawer component to the component list. Optional variant token (e.g. Antaro height N/M/K/C/D) is
     * included in the component model name when non-null/non-empty.
     *
     * @param context           the board calculation context
     * @param drawerSlideLength the length of the drawer slide
     * @param variantOrNull     optional variant token (e.g. {@code "N"}) — {@code null} for legacy format
     */
    public void addComponent(BoardCalculationContext context, int drawerSlideLength, String variantOrNull) {
        Objects.requireNonNull(context, "context cannot be null");

        // Format: "MODEL_{variant}_{length}_mm" if variant present, otherwise "MODEL_{length}_mm"
        StringBuilder modelBuilder = new StringBuilder(drawerModel.name());
        if (variantOrNull != null && !variantOrNull.isEmpty()) {
            modelBuilder.append(COMPONENT_MODEL_SEPARATOR).append(variantOrNull);
        }
        modelBuilder.append(COMPONENT_MODEL_SEPARATOR).append(drawerSlideLength)
                .append(COMPONENT_MODEL_SEPARATOR).append(MILLIMETER_SUFFIX);
        String componentModel = modelBuilder.toString();

        Optional<PriceEntryDto> drawerSlidePrice = context.priceCatalogFacade().getPrice(
                new ComponentPriceKey(ComponentCategoryEnum.DRAWER, componentModel));

        // Translation is based on drawer system type + variant + length (full model key)
        String translationKey = context.getComponentTranslationKey(
                ComponentCategoryEnum.DRAWER.name(), componentModel);

        context.componentList().add(DrawerComponent.builder()
                .category(ComponentCategoryEnum.DRAWER.name())
                .model(componentModel)
                .translationKey(translationKey)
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
            log.warn("Not enough space for drawer back height: {}", adjustedHeight);
            throw new DrawerCalculationException(
                    "ex.calculation.drawer.back.height.too.small",
                    "Not enough space for drawer back height: " + adjustedHeight,
                    Map.of(
                            "actualHeight", String.valueOf(adjustedHeight),
                            "minimumHeight", String.valueOf(minHeight)
                    ), true);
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
            throw new DrawerCalculationException(
                    "ex.calculation.drawer.value.not.found",
                    errorMessage + ": " + key,
                    Map.of("requestedKey", String.valueOf(key)));
        }
        return entry.getValue();
    }

    /**
     * Calculates internal boards for a single drawer with a known front height.
     *
     * <p>Used by {@code OvenTrayCalculator} (szuflada niska pod piekarnikiem) where the decorative
     * front board is managed separately (different material) and the slide component is added separately. This method
     * adds ONLY the internal wooden boards (base, back, sides, etc.).</p>
     *
     * <p>Dimensions are derived from the cabinet formula in {@code context}
     * (internalDepth, internalWidth) — the same source as regular drawer calculation.</p>
     *
     * @param context     the board calculation context
     * @param frontHeight the drawer front height in mm (used to derive back/side heights)
     */
    public final void calcBoardsForSingleDrawer(BoardCalculationContext context, int frontHeight) {
        Objects.requireNonNull(context, "context cannot be null");
        doCalcBoardsForFrontHeight(context, frontHeight);
    }

    /**
     * Template method — subclasses implement board calculation for a single drawer with a known front height. Called by
     * {@link #calcBoardsForSingleDrawer}.
     *
     * @param context     the board calculation context
     * @param frontHeight the drawer front height in mm
     */
    protected abstract void doCalcBoardsForFrontHeight(BoardCalculationContext context, int frontHeight);

    protected DrawerModelEnum getDrawerModel() {
        return drawerModel;
    }
}
