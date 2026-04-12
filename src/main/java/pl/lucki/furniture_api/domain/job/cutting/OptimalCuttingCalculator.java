package pl.lucki.furniture_api.domain.job.cutting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.JobCategoryEnum;
import pl.lucki.furniture_api.domain.job.exception.JobServiceException;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;
import pl.lucki.furniture_api.infrastructure.service.job.JobCatalogService;

/**
 * Optimized cutting calculator using Shelf-based bin packing algorithm.
 * <p>
 * Performance optimizations: - Shelf algorithm for rectangle placement: O(shelves) instead of O(width × height) -
 * Single packing strategy (area-descending) - best balance of speed and quality - Simplified cutting length estimation
 * - No redundant cutting length recalculations in optimizeSheetSize()
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OptimalCuttingCalculator {

    private final SheetConfigProvider sheetConfigProvider;
    private final JobCatalogService jobCatalogService;

    private static final int SQ_MM_IN_SQ_METER = 1_000_000;
    private static final int PRICE_SCALE = 6;
    private static final int DISPLAY_SCALE = 2;

    /**
     * Calculates cutting jobs and waste components for the given board set with default settings.
     *
     * @param boardSet set of boards to cut
     * @return CuttingCalculationResult containing cutting jobs and waste components
     */
    public CuttingCalculationResult calculate(Set<BoardDto> boardSet) {
        return calculate(boardSet, CuttingSettings.DEFAULT);
    }

    /**
     * Calculates cutting jobs and waste components for the given board set.
     *
     * <p>Waste filtering: only materials enabled in {@code settings.wasteFilter()} produce a
     * {@link SheetWasteDto} entry. Cutting jobs are always generated regardless of waste settings (the supplier always
     * performs the cuts).</p>
     *
     * <p>Grain continuity: when {@code settings.grainContinuityEnabled()} is true, boards whose
     * {@link BoardNameEnum#isGrainDirectionSensitive()} returns true are placed without rotation, preserving the visual
     * grain direction across all sheets.</p>
     *
     * @param boardSet set of boards to cut
     * @param settings user-configured cutting settings
     * @return CuttingCalculationResult containing cutting jobs and (filtered) waste components
     */
    public CuttingCalculationResult calculate(Set<BoardDto> boardSet, CuttingSettings settings) {
        if (boardSet == null || boardSet.isEmpty()) {
            return CuttingCalculationResult.empty();
        }

        List<CuttingDto> cuttingJobs = new ArrayList<>();
        List<SheetWasteDto> wasteComponents = new ArrayList<>();

        Map<BoardGroupingKey, List<BoardDto>> boardsMap = boardSet.stream()
                .flatMap(board -> Collections.nCopies(board.getQuantity(), board).stream())
                .collect(Collectors.groupingBy(
                        board -> new BoardGroupingKey(board.getBoardThickness(), board.getColor(), board.getMaterial())
                ));

        boardsMap.forEach((key, boardDtoList) -> {
            List<Sheet> usedSheets = packRectanglesOptimized(boardDtoList, settings.grainContinuityEnabled(),
                    settings.sheetSizeMode());

            CuttingDto cuttingDto = createCuttingDto(key, usedSheets);
            cuttingJobs.add(cuttingDto);

            // Respect waste filter — only create waste entry when the material is enabled
            if (settings.wasteFilter().shouldCalculateWasteFor(key.material())) {
                SheetWasteDto wasteDto = createWasteDto(key, boardDtoList, usedSheets);
                wasteComponents.add(wasteDto);
            }
        });

        return new CuttingCalculationResult(cuttingJobs, wasteComponents);
    }

    /**
     * Calculates cutting jobs and adds waste to component set.
     *
     * @deprecated Use {@link #calculate(Set)} instead which returns result without side effects.
     */
    @Deprecated(forRemoval = true)
    public List<CuttingDto> calculateToCuttingDto(Set<BoardDto> boardSet, Set<ComponentDto> componentSet) {
        CuttingCalculationResult result = calculate(boardSet);
        componentSet.addAll(result.wasteComponents());
        return result.cuttingJobs();
    }

    private CuttingDto createCuttingDto(BoardGroupingKey key, List<Sheet> usedSheets) {
        int totalCuttingLength = calculateTotalCuttingLength(usedSheets);
        // zaokraglenie w gore do pelnego metra - tak licza hurtownie
        double totalCuttingInMeters = BigDecimal.valueOf(totalCuttingLength)
                .divide(BigDecimal.valueOf(sheetConfigProvider.getMmInMeter()), 0, RoundingMode.CEILING)
                .doubleValue();

        CuttingTypeEnum cuttingTypeEnum = CuttingTypeEnum.getByBoardThickness(
                key.boardThickness(), sheetConfigProvider.getCuttingThicknessThreshold());
        CuttingDisplayInfo cuttingInfo = new CuttingDisplayInfo(key.boardThickness(), key.color(), key.material());

        String jobCode = JobCategoryEnum.BOARD_CUTTING.name();
        String variantCode = cuttingTypeEnum.name();
        String translationKey = jobCatalogService.getVariant(jobCode, variantCode)
                .map(JobCatalogService.JobVariantDto::translationKey)
                .orElse(null);

        return CuttingDto.builder()
                .category(jobCode)
                .type(variantCode)
                .translationKey(translationKey)
                .quantity(totalCuttingInMeters)
                .additionalInfo(cuttingInfo.toTranslationKeys())
                .thickness(key.boardThickness())
                .material(key.material())
                .color(key.color())
                .build();
    }

    private SheetWasteDto createWasteDto(BoardGroupingKey key, List<BoardDto> boardDtoList, List<Sheet> usedSheets) {
        // cena odpadu z pierwszej znalezionej plyty z ceną (jeśli jest)
        BigDecimal sheetWastePrice = boardDtoList.stream()
                .filter(boardDto -> boardDto.getPriceEntry() != null && boardDto.getPriceEntry().hasPrice())
                .map(boardDto -> boardDto.getPriceEntry().getPrice())
                .findFirst()
                .orElse(BigDecimal.ZERO);

        double wasteArea = BigDecimal.valueOf(calculateTotalWasteArea(usedSheets))
                .divide(new BigDecimal(SQ_MM_IN_SQ_METER), PRICE_SCALE, RoundingMode.HALF_UP)
                .setScale(DISPLAY_SCALE, RoundingMode.HALF_UP)
                .doubleValue();

        WasteDisplayInfo wasteInfo = new WasteDisplayInfo(key.boardThickness(), key.color(), key.material());

        return SheetWasteDto.builder()
                .category(ComponentCategoryEnum.SHEET_WASTE.name())
                .model(wasteInfo.toModelKey())
                .quantity(wasteArea)
                .additionalInfo(wasteInfo.toTranslationKeys())
                .priceEntry(PriceEntryDto.builder()
                        .price(sheetWastePrice)
                        .unit("m2")
                        .build())
                .totalPrice(sheetWastePrice.multiply(BigDecimal.valueOf(wasteArea)))
                .build();
    }

    /**
     * Fast packing using single strategy (area-descending). This provides good results for typical furniture board
     * layouts with much better performance than testing multiple strategies.
     */
    private List<Sheet> packRectanglesOptimized(List<BoardDto> boardDtoList, boolean grainContinuityEnabled,
            WasteSheetSizeMode sheetSizeMode) {
        if (boardDtoList.isEmpty()) {
            return new ArrayList<>();
        }

        // Sort by area descending (largest first) - best general-purpose heuristic
        List<Rectangle> rectangles = buildRectanglesSortedByArea(boardDtoList, grainContinuityEnabled);
        return placeRectangles(rectangles, sheetSizeMode);
    }

    /**
     * Builds rectangle list sorted by area (descending). When {@code grainContinuityEnabled} is true, grain-sensitive
     * boards receive {@code canRotate=false} so their orientation is preserved during bin-packing.
     */
    private List<Rectangle> buildRectanglesSortedByArea(List<BoardDto> boards, boolean grainContinuityEnabled) {
        // Sort by area descending, then by max side descending for tie-breaking
        Comparator<BoardDto> cmp = Comparator
                .<BoardDto>comparingInt(b -> b.getSideX() * b.getSideY()).reversed()
                .thenComparingInt(b -> Math.max(b.getSideX(), b.getSideY())).reversed();

        return boards.stream()
                .sorted(cmp)
                .map(b -> {
                    boolean canRotate = !grainContinuityEnabled || !isGrainSensitive(b);
                    return new Rectangle(b.getSideX(), b.getSideY(), canRotate);
                })
                .toList();
    }

    /**
     * Returns true when the board's grain direction must be preserved (i.e. it should not be rotated during cutting
     * optimisation).
     */
    private boolean isGrainSensitive(BoardDto board) {
        if (board.getBoardName() == null) {
            return false;
        }
        try {
            return BoardNameEnum.valueOf(board.getBoardName()).isGrainDirectionSensitive();
        } catch (IllegalArgumentException e) {
            return false; // unknown board name — allow rotation
        }
    }

    /**
     * Places rectangles on sheets using first-fit algorithm. Creates new sheets when rectangles don't fit on existing
     * ones. Optimizes sheet sizes after all rectangles are placed.
     */
    private List<Sheet> placeRectangles(List<Rectangle> rectangles, WasteSheetSizeMode sheetSizeMode) {
        List<Sheet> usedSheets = new ArrayList<>();

        for (Rectangle rectangle : rectangles) {
            boolean placed = tryPlaceOnExistingSheets(rectangle, usedSheets);

            if (!placed) {
                placed = createNewSheetAndPlace(rectangle, usedSheets, sheetSizeMode);
            }

            if (!placed) {
                log.error("Rectangle {} is too large to fit on a single sheet", rectangle);
                throw new JobServiceException(
                        "ex.calculation.job.rectangle.too.large",
                        "Rectangle %s is too large to fit on a single sheet.".formatted(rectangle),
                        Map.of("rectangle", rectangle.toString()));
            }
        }

        usedSheets.forEach(Sheet::optimizeSheetSize);
        return usedSheets;
    }

    private boolean tryPlaceOnExistingSheets(Rectangle rectangle, List<Sheet> sheets) {
        for (Sheet sheet : sheets) {
            if (sheet.placeRectangle(rectangle)) {
                return true;
            }
        }
        return false;
    }

    private boolean createNewSheetAndPlace(Rectangle rectangle, List<Sheet> sheets, WasteSheetSizeMode mode) {
        Sheet newSheet = Sheet.create(
                sheetConfigProvider.getMaxSheetWidth(mode),
                sheetConfigProvider.getMaxSheetLength(mode),
                sheetConfigProvider.getAvailableSheetSizes(mode),
                sheetConfigProvider.getCuttingLengthFactor());
        if (newSheet.placeRectangle(rectangle)) {
            sheets.add(newSheet);
            return true;
        }
        return false;
    }

    /**
     * Calculates total cutting length for all sheets.
     */
    public int calculateTotalCuttingLength(List<Sheet> sheets) {
        int total = 0;
        for (Sheet sheet : sheets) {
            total += sheet.calculateCuttingLength();
        }
        return total;
    }

    /**
     * Packs boards into sheets and returns the list of used sheets (no grain continuity, full sheet size).
     */
    public List<Sheet> packRectangles(List<BoardDto> boardDtoList) {
        return packRectanglesOptimized(boardDtoList, false, WasteSheetSizeMode.FULL);
    }

    /**
     * Calculates total waste area for all sheets.
     */
    public int calculateTotalWasteArea(List<Sheet> sheets) {
        int total = 0;
        for (Sheet sheet : sheets) {
            total += sheet.calculateWasteArea();
        }
        return total;
    }
}

record BoardGroupingKey(int boardThickness, String color, String material) {

}

/**
 * Type-safe display info for cutting jobs. Generates translation keys for frontend display.
 */
record CuttingDisplayInfo(int thicknessMm, String color, String material) {

    private static final String MM_SUFFIX = " mm";
    private static final String COLOR_PREFIX = "COLOR.";
    private static final String MATERIAL_PREFIX = "MATERIAL.";

    List<String> toTranslationKeys() {
        return List.of(
                thicknessMm + MM_SUFFIX,
                COLOR_PREFIX + requireValue(color, "color").toUpperCase(),
                MATERIAL_PREFIX + requireValue(material, "material").toUpperCase()
        );
    }

    private static String requireValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new JobServiceException(
                    "ex.calculation.job.board.metadata.missing",
                    "Board " + fieldName + " is required to build cutting display metadata."
            );
        }
        return value;
    }
}

/**
 * Type-safe display info for sheet waste. Generates translation keys and model key for frontend display.
 */
record WasteDisplayInfo(int thicknessMm, String color, String material) {

    private static final String MM_SUFFIX = " mm";
    private static final String COLOR_PREFIX = "COLOR.";
    private static final String MATERIAL_PREFIX = "MATERIAL.";

    String toModelKey() {
        return MATERIAL_PREFIX + requireValue(material, "material").toUpperCase();
    }

    List<String> toTranslationKeys() {
        return List.of(
                thicknessMm + MM_SUFFIX,
                COLOR_PREFIX + requireValue(color, "color").toUpperCase()
        );
    }

    private static String requireValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new JobServiceException(
                    "ex.calculation.job.board.metadata.missing",
                    "Board " + fieldName + " is required to build waste display metadata."
            );
        }
        return value;
    }
}
