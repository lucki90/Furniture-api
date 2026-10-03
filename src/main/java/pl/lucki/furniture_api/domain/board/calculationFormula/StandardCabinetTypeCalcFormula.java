package pl.lucki.furniture_api.domain.board.calculationFormula;

import java.util.ArrayList;
import java.util.List;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;

/**
 * Calculation formula for Standard cabinet type. Standard cabinets have external sides visible from outside.
 */
@NoArgsConstructor
public class StandardCabinetTypeCalcFormula extends AbstractCabinetTypeCalcFormula {

    @Override
    public int sideDepth(CabinetRequest request) {
        int boardDepth = boardBaseDepth(request);
        if (request.isNeedBacks() && !(request.isHangingOnRail() || request.isBackInGroove())) {
            return boardDepth - hdfThickness();
        }
        return boardDepth;
    }

    @Override
    public int wreathDepth(CabinetRequest request) {
        int boardDepth = boardBaseDepth(request);
        if (request.isNeedBacks()) {
            if (request.isBackInGroove() || request.isHangingOnRail()) {
                return boardDepth - hdfGrooveDistance();
            }
            return boardDepth - hdfThickness();
        }
        return boardDepth;
    }

    /**
     * Base depth for Standard-type boards (sides and wreaths): external depth minus front thickness, front shift and
     * veneer thickness. Shared between {@link #sideDepth} and {@link #wreathDepth}.
     */
    private int boardBaseDepth(CabinetRequest request) {
        return request.getDepth()
                - request.getMaterialRequest().getFrontBoardThickness()
                - frontShift()
                - veneerThickness();
    }

    @Override
    public int shelfDepth(CabinetRequest request) {
        return wreathDepth(request) - shelfCutoutDepth();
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
            frontHeight += extendedFront();
        }
        return frontHeight;
    }

    @Override
    public int singleFrontWidth(CabinetRequest request, int veneersNumber) {
        int externalWidth = request.getWidth();
        return externalWidth
                - (2 * spaceBetweenSideAndFront())
                - veneerAdjustment(veneersNumber);
    }

    @Override
    public int doubleFrontWidth(CabinetRequest request, int veneersNumber) {
        int externalWidth = request.getWidth();
        return (externalWidth
                - (2 * spaceBetweenSideAndFront())
                - verticallySpaceBetweenTwoFronts()
                - veneerAdjustment(veneersNumber * 2)) / 2;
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

    @Override
    public List<Integer> drawerCustomFrontHeights(CabinetRequest request, int veneerQuantity) {
        int quantity = getDrawerQuantityOrThrow(request);
        var details = request.getDrawerRequest().getDrawerFrontDetails();
        int expectedTotal = request.getHeight() - 2 * spaceBetweenWreathAndFront()
                - (quantity - 1) * horizontallySpaceBetweenTwoFronts();
        long actualTotal = details.stream().mapToLong(detail -> detail.getHeight()).sum();
        if (actualTotal != expectedTotal) {
            throw new BoardServiceException("ex.validation.failed",
                    "CUSTOM drawer front heights must fill the cabinet after gaps: expected="
                            + expectedTotal + ", actual=" + actualTotal);
        }
        int veneerCorrection = veneerAdjustment(veneerQuantity);
        return details.stream().map(detail -> detail.getHeight() - veneerCorrection).toList();
    }

    /**
     * Computes plate heights for MIXED_LOW_TOP drawer layout (book Wasiak v.2.3 str. 40, 43, 166): one narrow front on
     * top + remaining equal-height taller fronts.
     *
     * <p>Algorithm (with default settings: spaceWreathFront=3, horizSpace=3):</p>
     * <pre>
     *   totalSpaces       = 2·spaceWreathFront + (qty−1)·horizSpace
     *   totalExternal     = H − totalSpaces                                     // external (visible) total
     *   highExternal      = (totalExternal − lowExternalHeightMm) / (qty − 1)   // each tall front, external
     *   lowPlate          = lowExternalHeightMm   − veneers·1                   // plate dim (minus edge veneer)
     *   highPlate         = highExternal          − veneers·1
     * </pre>
     *
     * <p>Reference case (H=720, qty=3, lowExternal=141, veneers=0):
     * totalSpaces = 6 + 6 = 12; totalExternal = 708; highExternal = (708−141)/2 = 283; result plates [141, 283, 283] —
     * matches book table at str. 166.</p>
     */
    @Override
    public List<Integer> drawerMixedLowTopFrontHeights(CabinetRequest request, int veneerQuantity,
            int lowExternalHeightMm) {
        int qty = getDrawerQuantityOrThrow(request);
        if (qty < 2) {
            throw new BoardServiceException("ex.drawer.mixed.qty.min",
                    "MIXED_LOW_TOP drawer layout requires at least 2 drawers (current: " + qty + ")");
        }
        if (lowExternalHeightMm <= 0) {
            throw new BoardServiceException("ex.drawer.mixed.lowHeight.invalid",
                    "MIXED_LOW_TOP requires lowExternalHeightMm > 0 (current: " + lowExternalHeightMm + ")");
        }

        int totalSpaces = 2 * spaceBetweenWreathAndFront() + (qty - 1) * horizontallySpaceBetweenTwoFronts();
        int totalExternal = request.getHeight() - totalSpaces;
        if (totalExternal <= lowExternalHeightMm) {
            throw new BoardServiceException("ex.drawer.mixed.layout.tooSmall",
                    "Cabinet too short for MIXED_LOW_TOP layout: H=" + request.getHeight()
                            + ", lowExternal=" + lowExternalHeightMm + ", availableForHigh=" + (totalExternal
                            - lowExternalHeightMm));
        }
        int highExternal = (totalExternal - lowExternalHeightMm) / (qty - 1);

        int veneerCorrection = veneerAdjustment(veneerQuantity);
        int lowPlate = lowExternalHeightMm - veneerCorrection;
        int highPlate = highExternal - veneerCorrection;

        List<Integer> result = new ArrayList<>(qty);
        result.add(lowPlate);
        for (int i = 1; i < qty; i++) {
            result.add(highPlate);
        }
        return result;
    }
}
