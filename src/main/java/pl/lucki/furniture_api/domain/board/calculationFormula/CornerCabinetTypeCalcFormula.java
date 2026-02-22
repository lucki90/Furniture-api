package pl.lucki.furniture_api.domain.board.calculationFormula;

import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.EXTENDED_FRONT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.FRONT_SHIFT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_GROOVE_DISTANCE;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_THICKNESS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.VENEER;

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;

/**
 * Calculation formula for Corner cabinet type (L-shape).
 *
 * <p>Corner cabinets have special geometry:</p>
 * <ul>
 *   <li>Two widths: widthA (main wall) and widthB (side wall)</li>
 *   <li>Two sides (external, one for each wall)</li>
 *   <li>L-shaped top and bottom wreaths</li>
 *   <li>L-shaped shelves (if using fixed shelves)</li>
 *   <li>Two backs (one for each wall)</li>
 *   <li>Two doors (one for each wall opening)</li>
 * </ul>
 *
 * <p>Note: For corner cabinets, 'width' in CabinetRequest refers to widthA.
 * WidthB is stored in CornerCabinetRequest.</p>
 */
//TODO to jest wstepny kalkulator naroznej szafki - nalezy go doprcowac, uwzglednic rozne rodzaje szafek narozych.

@NoArgsConstructor
public class CornerCabinetTypeCalcFormula extends AbstractCabinetTypeCalcFormula {

    /**
     * Gets widthB from corner request, falls back to widthA if not available.
     */
    private int getWidthB(CabinetRequest request) {
        CornerCabinetRequest cornerRequest = request.getCornerRequest();
        if (cornerRequest != null) {
            return cornerRequest.getWidthB();
        }
        // Fallback to square corner if no corner request
        return request.getWidth();
    }

    @Override
    public int sideDepth(CabinetRequest request) {
        int externalDepth = request.getDepth();
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();
        boolean needBacks = request.isNeedBacks();

        int boardDepth = externalDepth - frontThickness - FRONT_SHIFT.getDistance()
                - VENEER.getDistance();

        if (needBacks && !(request.isHangingOnRail() || request.isBackInGroove())) {
            return boardDepth - HDF_THICKNESS.getDistance();
        }
        return boardDepth;
    }

    @Override
    public int wreathDepth(CabinetRequest request) {
        int externalDepth = request.getDepth();
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();
        boolean needBacks = request.isNeedBacks();

        int boardDepth = externalDepth - frontThickness - FRONT_SHIFT.getDistance()
                - VENEER.getDistance();

        if (needBacks) {
            if (request.isBackInGroove() || request.isHangingOnRail()) {
                return boardDepth - HDF_GROOVE_DISTANCE.getDistance();
            }
            return boardDepth - HDF_THICKNESS.getDistance();
        }
        return boardDepth;
    }

    /**
     * Calculates the total width of L-shaped wreath/bottom. This is the combined width: widthA + widthB - depth (corner
     * overlap).
     */
    @Override
    public int wreathWidth(CabinetRequest request) {
        int widthA = request.getWidth();
        int widthB = getWidthB(request);
        int depth = request.getDepth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        // L-shape total width: widthA + widthB - depth (for the corner overlap)
        // Minus 2x thickness for the side boards
        return widthA + widthB - depth - (2 * thickness);
    }

    @Override
    public int shelfDepth(CabinetRequest request) {
        return wreathDepth(request) - shelfCutoutDepth();
    }

    /**
     * L-shaped shelf width - same as wreath width.
     */
    @Override
    public int shelfWidth(CabinetRequest request) {
        return wreathWidth(request);
    }

    @Override
    public int frontHeight(CabinetRequest request, int veneersNumber) {
        return frontHeight(request.getHeight(), request.getMaterialRequest().getBoxBoardThickness(),
                veneersNumber, request.isHanging(), request.isFrontExtended());
    }

    @Override
    public int frontHeight(int externalHeight, int boardThickness, int veneerQuantity, boolean isHanging,
            boolean isFrontExtended) {
        int frontHeight = externalHeight
                - (2 * spaceBetweenWreathAndFront())
                - veneerAdjustment(veneerQuantity);

        if (isHanging && isFrontExtended) {
            frontHeight += EXTENDED_FRONT.getDistance();
        }
        return frontHeight;
    }

    /**
     * Front width for wall A (main wall door). Uses the opening width which is depth - thickness.
     */
    @Override
    public int singleFrontWidth(CabinetRequest request, int veneersNumber) {
        // For corner cabinet, the single front covers the opening on wall A
        // Opening width = depth - side thickness - front spacing
        int depth = request.getDepth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        return depth - thickness
                - (2 * spaceBetweenSideAndFront())
                - veneerAdjustment(veneersNumber);
    }

    /**
     * Front width for wall B (side wall door). For corner cabinets, this returns the width of the second door.
     */
    @Override
    public int doubleFrontWidth(CabinetRequest request, int veneersNumber) {
        // For corner cabinet, each wall has its own door
        // Both doors have similar width calculation based on depth
        return singleFrontWidth(request, veneersNumber);
    }

    /**
     * Drawer front height - corner cabinets typically don't have drawers, but we implement for completeness.
     */
    @Override
    public int drawerXEqualsFrontHeight(CabinetRequest request, int veneerQuantity) {
        int externalHeight = request.getHeight();
        int drawerQuantity = getDrawerQuantityOrThrow(request);

        return (externalHeight
                - (2 * spaceBetweenWreathAndFront())
                - ((drawerQuantity - 1) * horizontallySpaceBetweenTwoFronts())) / drawerQuantity
                - veneerAdjustment(veneerQuantity);
    }

    /**
     * Back width for one wall (A). Corner cabinet has two backs - one for each wall.
     */
    @Override
    public int backWidthHDF(CabinetRequest request) {
        // Width of back panel for wall A
        int widthA = request.getWidth();
        int depth = request.getDepth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        // Back panel covers from side to depth point
        return widthA - depth - thickness + veneerThickness();
    }

    /**
     * Gets the width of back panel for wall B. Called separately when calculating corner cabinet boards.
     */
    public int backWidthHDFWallB(CabinetRequest request) {
        int widthB = getWidthB(request);
        int depth = request.getDepth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        return widthB - depth - thickness + veneerThickness();
    }

    // ==================== CORNER-SPECIFIC CALCULATIONS ====================

    /**
     * Gets the diagonal distance in the corner (for structural calculations).
     */
    public int cornerDiagonalWidth(CabinetRequest request) {
        int depth = request.getDepth();
        // Diagonal = sqrt(depth² + depth²) ≈ depth * 1.414
        return (int) Math.round(depth * Math.sqrt(2));
    }

    /**
     * Calculates area of L-shaped wreath/bottom for pricing. Area = widthA * depth + (widthB - depth) * depth
     */
    public int lShapeArea(CabinetRequest request) {
        int widthA = request.getWidth();
        int widthB = getWidthB(request);
        int depth = wreathDepth(request);

        // L-shape area: main rectangle + side extension
        return (widthA * depth) + ((widthB - depth) * depth);
    }
}
