package pl.lucki.furniture_api.domain.board.calculationFormula;

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;

/**
 * Calculation formula for Corner cabinet type — L-shaped (Type A).
 *
 * <p>Type A corner cabinets have L-shaped geometry with two arms:</p>
 * <ul>
 *   <li>Two widths: widthA (main wall) and widthB (side wall)</li>
 *   <li>Two side panels (one per arm, same depth)</li>
 *   <li>Two-part bottom wreath (L-shaped from 2 rectangular plates):
 *     <ul>
 *       <li>Part A: (widthA - T) × wreathDepth</li>
 *       <li>Part B: (widthB - depth) × wreathDepth</li>
 *     </ul>
 *   </li>
 *   <li>4 top wreath strips when covered with countertop (2 per arm × 80mm)</li>
 *   <li>Two-part shelves (2 rectangular plates per shelf, same proportions as wreaths)</li>
 *   <li>Two HDF back panels (one per arm)</li>
 *   <li>Corner structural panel (ścianka narożna) 100mm at inner corner</li>
 * </ul>
 *
 * <p>Mechanisms: FIXED_SHELVES, NONE, CAROUSEL_270, CAROUSEL_360.</p>
 *
 * <p>Note: For corner cabinets, 'width' in CabinetRequest refers to widthA.
 * WidthB is stored in CornerCabinetRequest.</p>
 */
@NoArgsConstructor
public class CornerCabinetTypeCalcFormula extends AbstractCabinetTypeCalcFormula {

    private static final int CORNER_PANEL_WIDTH_MM = 100;

    /**
     * Gets widthB from corner request, falls back to widthA if not available.
     * widthB is Integer (nullable for Type B blind corners), but this formula
     * is only used for Type A (CabinetTypeEnum.CORNER) where widthB is always set.
     */
    private int getWidthB(CabinetRequest request) {
        CornerCabinetRequest cornerRequest = request.getCornerRequest();
        if (cornerRequest != null) {
            Integer widthB = cornerRequest.getWidthB();
            return widthB != null ? widthB : request.getWidth();
        }
        // Fallback to square corner if no corner request
        return request.getWidth();
    }

    // ==================== TYPE FLAGS ====================

    @Override
    public boolean isCornerLShaped() {
        return true;
    }

    // ==================== SIDE DIMENSIONS ====================

    @Override
    public int sideDepth(CabinetRequest request) {
        int externalDepth = request.getDepth();
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();
        boolean needBacks = request.isNeedBacks();

        int boardDepth = externalDepth - frontThickness - frontShift() - veneerThickness();

        if (needBacks && !(request.isHangingOnRail() || request.isBackInGroove())) {
            return boardDepth - hdfThickness();
        }
        return boardDepth;
    }

    // ==================== WREATH DIMENSIONS ====================

    @Override
    public int wreathDepth(CabinetRequest request) {
        int externalDepth = request.getDepth();
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();
        boolean needBacks = request.isNeedBacks();

        int boardDepth = externalDepth - frontThickness - frontShift() - veneerThickness();

        if (needBacks) {
            if (request.isBackInGroove() || request.isHangingOnRail()) {
                return boardDepth - hdfGrooveDistance();
            }
            return boardDepth - hdfThickness();
        }
        return boardDepth;
    }

    /**
     * For L-shaped corner: width of bottom wreath arm A = widthA - T.
     * This is Part A of the two-piece L-shaped bottom wreath.
     */
    @Override
    public int wreathWidthPartA(CabinetRequest request) {
        return request.getWidth() - request.getMaterialRequest().getBoxBoardThickness();
    }

    /**
     * For L-shaped corner: width of bottom wreath arm B = widthB - depth.
     * This is Part B of the two-piece L-shaped bottom wreath.
     */
    @Override
    public int wreathWidthPartB(CabinetRequest request) {
        return getWidthB(request) - request.getDepth();
    }

    /**
     * Combined wreath width (for backward compatibility). Not used directly in L-shaped calculations
     * (WreathCalculator branches to wreathWidthPartA/B for isCornerLShaped=true).
     * Returns Part A width as representative value.
     */
    @Override
    public int wreathWidth(CabinetRequest request) {
        return wreathWidthPartA(request);
    }

    // ==================== SHELF DIMENSIONS ====================

    @Override
    public int shelfDepth(CabinetRequest request) {
        return wreathDepth(request) - shelfCutoutDepth();
    }

    /**
     * For L-shaped corner: shelf Part A width = wreathWidthPartA (no cutout for corner shelves).
     */
    @Override
    public int shelfWidthPartA(CabinetRequest request) {
        return wreathWidthPartA(request);
    }

    /**
     * For L-shaped corner: shelf Part B width = wreathWidthPartB (no cutout for corner shelves).
     */
    @Override
    public int shelfWidthPartB(CabinetRequest request) {
        return wreathWidthPartB(request);
    }

    /**
     * Combined shelf width (not used directly — ShelfCalculator branches for isCornerLShaped).
     */
    @Override
    public int shelfWidth(CabinetRequest request) {
        return wreathWidthPartA(request);
    }

    // ==================== FRONT DIMENSIONS ====================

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
            frontHeight += extendedFront();
        }
        return frontHeight;
    }

    /**
     * Front width for wall A opening (arm A door). Uses depth - T - 2×gap formula.
     */
    @Override
    public int singleFrontWidth(CabinetRequest request, int veneersNumber) {
        int depth = request.getDepth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        return depth - thickness
                - (2 * spaceBetweenSideAndFront())
                - veneerAdjustment(veneersNumber);
    }

    /**
     * Front width for wall B opening (arm B door). Same formula as arm A (symmetric openings).
     */
    @Override
    public int doubleFrontWidth(CabinetRequest request, int veneersNumber) {
        return singleFrontWidth(request, veneersNumber);
    }

    @Override
    public int drawerXEqualsFrontHeight(CabinetRequest request, int veneerQuantity) {
        int externalHeight = request.getHeight();
        int drawerQuantity = getDrawerQuantityOrThrow(request);

        return (externalHeight
                - (2 * spaceBetweenWreathAndFront())
                - ((drawerQuantity - 1) * horizontallySpaceBetweenTwoFronts())) / drawerQuantity
                - veneerAdjustment(veneerQuantity);
    }

    // ==================== HDF BACK PANEL DIMENSIONS ====================

    /**
     * Width of HDF back panel for arm A (wall A side).
     */
    @Override
    public int backWidthHDF(CabinetRequest request) {
        int widthA = request.getWidth();
        int depth = request.getDepth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        return widthA - depth - thickness + veneerThickness();
    }

    /**
     * Width of HDF back panel for arm B (wall B side).
     * Used by BackPanelCalculator when isCornerLShaped()=true to add the second HDF panel.
     */
    @Override
    public int backWidthHDFWallB(CabinetRequest request) {
        int widthB = getWidthB(request);
        int depth = request.getDepth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        return widthB - depth - thickness + veneerThickness();
    }

    // ==================== CORNER STRUCTURAL PANEL ====================

    /**
     * Width of the corner structural panel (ścianka narożna).
     * Fixed at 100mm for all L-shaped corner cabinets.
     */
    @Override
    public int cornerPanelWidthMm() {
        return CORNER_PANEL_WIDTH_MM;
    }

    // ==================== UTILITY ====================

    /**
     * Calculates area of L-shaped wreath/bottom for pricing. Area = widthA × depth + (widthB - depth) × depth.
     */
    public int lShapeArea(CabinetRequest request) {
        int widthA = request.getWidth();
        int widthB = getWidthB(request);
        int depth = wreathDepth(request);

        return (widthA * depth) + ((widthB - depth) * depth);
    }
}
