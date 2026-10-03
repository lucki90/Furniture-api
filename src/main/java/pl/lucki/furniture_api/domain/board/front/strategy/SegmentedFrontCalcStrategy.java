package pl.lucki.furniture_api.domain.board.front.strategy;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.DISHWASHER_FRONT;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;

import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.calculationFormula.InsetFrontCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcFactory;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.structure.SegmentCabinetRequests;
import pl.lucki.furniture_api.domain.board.structure.SegmentCalculator;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;

/**
 * Front calculation strategy for segmented cabinets (e.g., tall cabinet/słupek).
 * <p>
 * This strategy iterates through all segments and calculates fronts for each segment:
 * <ul>
 *   <li>DRAWER segments - delegates to drawer calculator</li>
 *   <li>DOOR segments (ONE_DOOR/TWO_DOORS) - creates door fronts</li>
 *   <li>OPEN_SHELF segments - no fronts needed</li>
 * </ul>
 * <p>
 * Each segment's front height is calculated based on the segment height,
 * not the full cabinet height.
 */
@Slf4j
public class SegmentedFrontCalcStrategy implements FrontCalcInterface {

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        Objects.requireNonNull(context, "BoardCalculationContext cannot be null");

        CabinetRequest cabinetRequest = context.cabinetRequest();
        List<SegmentRequest> sortedSegments = SegmentCalculator.sortedSegments(cabinetRequest);

        if (sortedSegments.isEmpty()) {
            return context.resultBoardList();
        }

        log.debug("Obliczam fronty dla {} segmentów.", sortedSegments.size());

        // Calculate fronts for each segment
        for (int index = 0; index < sortedSegments.size(); index++) {
            calculateSegmentFront(context, sortedSegments.get(index), index);
        }

        return context.resultBoardList();
    }

    private void calculateSegmentFront(BoardCalculationContext context, SegmentRequest segment, int segmentIndex) {
        SegmentTypeEnum segmentType = segment.getSegmentType();
        FrontTypeEnum frontType = segment.getFrontType();

        if (segmentType == null) {
            return;
        }

        switch (segmentType) {
            case DRAWER -> calculateDrawerSegmentFront(context, segment, segmentIndex);
            case DOOR -> calculateDoorSegmentFront(context, segment, frontType, segmentIndex, FRONT_NAME);
            case OPEN_SHELF -> {
                // No front for open shelf segments
            }
            case OVEN, MICROWAVE -> {
                // No front for appliance slot segments — appliance fills the opening
            }
            case DISHWASHER -> calculateDoorSegmentFront(context, segment, FrontTypeEnum.ONE_DOOR, segmentIndex,
                    DISHWASHER_FRONT);
            case FRIDGE_BUILT_IN -> calculateFridgeSegmentFront(context, segment, segmentIndex);
        }
    }

    /**
     * Calculates drawer fronts for a DRAWER segment. Uses the existing drawer calculator infrastructure.
     */
    private void calculateDrawerSegmentFront(BoardCalculationContext context, SegmentRequest segment,
            int segmentIndex) {
        DrawerRequest drawerRequest = segment.getDrawerRequest();
        if (drawerRequest == null) {
            throw new BoardServiceException(
                    "ex.drawer.request.required",
                    "DrawerRequest is required for DRAWER segment, orderIndex: " + segment.getOrderIndex());
        }

        DrawerModelEnum drawerModel = drawerRequest.getDrawerModel();
        if (drawerModel == null) {
            throw new BoardServiceException(
                    "ex.drawer.model.required",
                    "DrawerModel is required for DRAWER segment, orderIndex: " + segment.getOrderIndex());
        }

        DrawerCalcFactory drawerCalcFactory = context.drawerCalcFactory();
        if (drawerCalcFactory == null) {
            throw new BoardServiceException(
                    "ex.board.calculation.error",
                    "DrawerCalcFactory is required in context for DRAWER segment, orderIndex: "
                            + segment.getOrderIndex());
        }

        log.debug("Obliczam szuflady dla segmentu DRAWER (orderIndex={}, model={}).",
                segment.getOrderIndex(), drawerModel);

        // Create a temporary cabinet request with segment-specific height and drawer config
        CabinetRequest segmentCabinetRequest = SegmentCabinetRequests.forSegment(
                context.cabinetRequest(), segment, FrontTypeEnum.DRAWER);

        // Create segment-specific context
        BoardCalculationContext segmentContext = BoardCalculationContext.builder()
                .cabinetRequest(segmentCabinetRequest)
                .resultBoardList(context.resultBoardList())
                .componentList(context.componentList())
                .priceCatalogFacade(context.priceCatalogFacade())
                .boardCalculator(calculatorForSegment(context, segment, segmentIndex))
                .drawerCalcFactory(drawerCalcFactory)
                .componentCatalogService(context.componentCatalogService())
                .build();

        DrawerCalcInterface drawerCalculator = drawerCalcFactory.createCalculator(drawerModel);
        drawerCalculator.calcDrawers(segmentContext);
    }

    /**
     * Calculates door fronts for a DOOR segment (boardName {@code FRONT_NAME}, z zawiasami) or the front of a built-in
     * dishwasher ({@code DISHWASHER_FRONT} — mocowany do drzwi sprzętu, bez zawiasów).
     */
    private void calculateDoorSegmentFront(BoardCalculationContext context, SegmentRequest segment,
            FrontTypeEnum frontType, int segmentIndex, BoardNameEnum boardName) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest material = cabinetRequest.getMaterialRequest();

        if (material == null || material.getFrontMaterial() == null) {
            throw new BoardServiceException(
                    "ex.cabinet.materialRequest.required",
                    "MaterialRequest with front material is required for DOOR segment, orderIndex: "
                            + segment.getOrderIndex());
        }

        int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
        String veneerColor = veneerQuantity == 0 ? null : material.getFrontVeneerColor();

        boolean flap = frontType == FrontTypeEnum.UPWARDS || frontType == FrontTypeEnum.DOWNWARDS;
        if (frontType != FrontTypeEnum.ONE_DOOR && frontType != FrontTypeEnum.TWO_DOORS && !flap) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.front.type.unsupported",
                    "DOOR segment supports only ONE_DOOR, TWO_DOORS, UPWARDS or DOWNWARDS, orderIndex: "
                            + segment.getOrderIndex());
        }

        // Klapa to jedna płyta na segment, jak pojedyncze drzwi; znacznik segmentu kieruje dobór okuć.
        CabinetRequest segmentRequest = SegmentCabinetRequests.forSegment(context.cabinetRequest(), segment,
                flap ? FrontTypeEnum.ONE_DOOR : frontType);
        CabinetTypeCalcFormulaInterface segmentFormula = calculatorForSegment(context, segment, segmentIndex);
        int frontHeight = segmentFormula.frontHeight(segmentRequest, veneerQuantity);
        List<Integer> frontWidths = frontType == FrontTypeEnum.TWO_DOORS
                ? segmentFormula.doubleFrontWidths(segmentRequest, veneerQuantity)
                : List.of(segmentFormula.singleFrontWidth(segmentRequest, veneerQuantity));

        // Create front board(s)
        for (int frontWidth : frontWidths) {
            BoardDto front = BoardDto.builder()
                    .quantity(1)
                    .veneerX(veneerQuantity)
                    .veneerY(veneerQuantity)
                    .boardThickness(material.getFrontBoardThickness())
                    .sideX(frontHeight)
                    .sideY(frontWidth)
                    .color(material.getFrontColor())
                    .veneerColor(veneerColor)
                    .material(material.getFrontMaterial())
                    .varnished(cabinetRequest.isVarnishedFront())
                    .boardName(boardName.name())
                    .segmentIndex(flap ? segmentIndex : null)
                    .build();

            context.addBoard(front);
        }
    }

    /**
     * Calculates fridge fronts for a FRIDGE_BUILT_IN segment.
     * <p>
     * Uses the segment height as the effective cabinet height, so FridgeTwoDoorsStrategy and
     * OneInternalFrontCalcStrategy calculate front dimensions for the fridge section only (not the full cabinet height
     * which includes upper sections). The lowerFrontHeightMm is copied from the original cabinet request.
     * </p>
     */
    private void calculateFridgeSegmentFront(BoardCalculationContext context, SegmentRequest segment,
            int segmentIndex) {
        FrontTypeEnum frontType = segment.getFrontType();
        if (frontType == null) {
            frontType = FrontTypeEnum.FRIDGE_TWO_DOORS; // safe default
        }

        // Build a modified request: height = fridge section height, lowerFrontHeightMm from original
        CabinetRequest original = context.cabinetRequest();
        CabinetRequest fridgeSegmentRequest = CabinetRequest.builder()
                .kitchenCabinetType(original.getKitchenCabinetType())
                .cabinetType(original.getCabinetType())
                .openingType(original.getOpeningType())
                .height(segment.getHeight()) // fridge section height (not total cabinet height)
                .width(original.getWidth())
                .depth(original.getDepth())
                .shelfQuantity(0)
                .frontType(frontType)
                .frontMountingType(original.getFrontMountingType())
                .varnishedFront(original.isVarnishedFront())
                .isFrontExtended(original.isFrontExtended())
                .drawerRequest(null)
                .materialRequest(original.getMaterialRequest())
                .needBacks(original.isNeedBacks())
                .isStandingOnFeet(original.isStandingOnFeet())
                .isCoveredWithCounterTop(false)
                .isHanging(original.isHanging())
                .isHangingOnRail(original.isHangingOnRail())
                .isBackInGroove(original.isBackInGroove())
                .lowerFrontHeightMm(original.getLowerFrontHeightMm()) // carry over for FRIDGE_TWO_DOORS
                .segments(null)
                .build();

        BoardCalculationContext fridgeContext = BoardCalculationContext.builder()
                .cabinetRequest(fridgeSegmentRequest)
                .resultBoardList(context.resultBoardList())
                .componentList(context.componentList())
                .priceCatalogFacade(context.priceCatalogFacade())
                .boardCalculator(calculatorForSegment(context, segment, segmentIndex))
                .drawerCalcFactory(context.drawerCalcFactory())
                .componentCatalogService(context.componentCatalogService())
                .build();

        frontType.createCalculator().calcFronts(fridgeContext);
    }

    private CabinetTypeCalcFormulaInterface calculatorForSegment(BoardCalculationContext context,
            SegmentRequest segment, int segmentIndex) {
        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();
        if (calculator instanceof InsetFrontCabinetCalcFormula insetFormula) {
            int openingHeight = insetFormula.segmentOpeningHeight(
                    context.cabinetRequest(), segment.getHeight(), segmentIndex);
            return insetFormula.forOpeningHeight(openingHeight);
        }
        return calculator;
    }
}
