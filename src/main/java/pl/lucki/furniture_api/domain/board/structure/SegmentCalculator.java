package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SEGMENT_DIVIDER_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SHELF_NAME;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.shelf.ShelfSupportComponent;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;

/**
 * Calculator for segmented cabinets (e.g., tall cabinet/słupek).
 * <p>
 * Handles:
 * <ul>
 *   <li>Horizontal dividers between segments</li>
 *   <li>Shelves within DOOR and OPEN_SHELF segments</li>
 *   <li>Shelf supports for each segment</li>
 * </ul>
 * <p>
 * Note: Drawer boards and fronts are calculated separately by SegmentedFrontCalcStrategy.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SegmentCalculator implements StructurePartCalculator {

    private static final int SHELF_SUPPORTS_PER_SHELF = 4;
    private static final String SHELF_SUPPORT_MODEL_STANDARD = "STANDARD";

    private final ComponentCatalogService componentCatalogService;

    /**
     * Returns segments sorted by orderIndex (ascending = top to bottom). Used also by
     * {@link pl.lucki.furniture_api.domain.board.front.strategy.SegmentedFrontCalcStrategy}.
     *
     * @param cabinetRequest the cabinet request
     * @return immutable sorted list; empty if no segments defined
     */
    public static List<SegmentRequest> sortedSegments(CabinetRequest cabinetRequest) {
        List<SegmentRequest> segments = cabinetRequest.getSegments();
        if (segments == null || segments.isEmpty()) {
            return Collections.emptyList();
        }
        return segments.stream()
                .sorted(Comparator.comparingInt(SegmentRequest::getOrderIndex))
                .toList();
    }

    /**
     * Checks if a cabinet request has segments defined.
     *
     * @param cabinetRequest the cabinet request
     * @return true if segments are defined and not empty
     */
    public static boolean hasSegments(CabinetRequest cabinetRequest) {
        List<SegmentRequest> segments = cabinetRequest.getSegments();
        return segments != null && !segments.isEmpty();
    }

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        List<SegmentRequest> sortedSegments = sortedSegments(cabinetRequest);

        if (sortedSegments.isEmpty()) {
            return; // Not a segmented cabinet
        }

        log.debug("Obliczam strukturę dla {} segmentów.", sortedSegments.size());

        // Add horizontal dividers between segments (not after the last one)
        for (int i = 0; i < sortedSegments.size() - 1; i++) {
            addHorizontalDivider(context);
        }

        // Process each segment
        for (SegmentRequest segment : sortedSegments) {
            processSegment(context, segment);
        }
    }

    private void processSegment(BoardCalculationContext context, SegmentRequest segment) {
        SegmentTypeEnum segmentType = segment.getSegmentType();

        if (segmentType == SegmentTypeEnum.DOOR || segmentType == SegmentTypeEnum.OPEN_SHELF) {
            // Add shelves for door and open shelf segments
            Integer shelfQuantity = segment.getShelfQuantity();
            if (shelfQuantity != null && shelfQuantity > 0) {
                log.debug("Dodaję {} półek dla segmentu typu {}.", shelfQuantity, segmentType);
                addSegmentShelves(context, shelfQuantity);
                addShelfSupports(context, shelfQuantity);
            }
        }
        // DRAWER segments - drawer boards are calculated by SegmentedFrontCalcStrategy
    }

    /**
     * Adds a horizontal divider board between segments. This is similar to a wreath/shelf but specifically marks
     * segment boundaries.
     */
    private void addHorizontalDivider(BoardCalculationContext context) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        // Divider has same dimensions as wreath
        int dividerWidth = calculator.wreathWidth(cabinetRequest);
        int dividerDepth = calculator.wreathDepth(cabinetRequest);

        context.addBoard(BoardDto.builder()
                .quantity(1)
                .veneerY(1)
                .veneerX(0)
                .sideY(dividerWidth)
                .sideX(dividerDepth)
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(SEGMENT_DIVIDER_NAME.name())
                .build());
    }

    /**
     * Adds shelf boards for a segment.
     */
    private void addSegmentShelves(BoardCalculationContext context, int shelfQuantity) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        int shelfWidth = calculator.shelfWidth(cabinetRequest);
        int shelfDepth = calculator.shelfDepth(cabinetRequest);

        for (int i = 0; i < shelfQuantity; i++) {
            context.addBoard(BoardDto.builder()
                    .quantity(1)
                    .veneerY(1)
                    .veneerX(0)
                    .sideY(shelfWidth)
                    .sideX(shelfDepth)
                    .boardThickness(m.getBoxBoardThickness())
                    .color(m.getBoxColor())
                    .veneerColor(m.getBoxVeneerColor())
                    .material(m.getBoxMaterial())
                    .boardName(SHELF_NAME.name())
                    .build());
        }
    }

    /**
     * Adds shelf support components for shelves in a segment.
     */
    private void addShelfSupports(BoardCalculationContext context, int shelfQuantity) {
        context.addComponent(ShelfSupportComponent.builder()
                .category(ComponentCategoryEnum.SHELF_SUPPORT.name())
                .model(SHELF_SUPPORT_MODEL_STANDARD)
                .quantity((double) shelfQuantity * SHELF_SUPPORTS_PER_SHELF)
                .translationKey(getTranslationKey())
                .build());
    }

    private String getTranslationKey() {
        return componentCatalogService.getVariant(
                        ComponentCategoryEnum.SHELF_SUPPORT.name(),
                        SHELF_SUPPORT_MODEL_STANDARD)
                .map(ComponentCatalogService.ComponentVariantDto::translationKey)
                .orElse(null);
    }
}
