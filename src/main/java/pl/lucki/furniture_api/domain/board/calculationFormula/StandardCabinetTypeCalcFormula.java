package pl.lucki.furniture_api.domain.board.calculationFormula; 

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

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
}
