package pl.lucki.furniture_api.domain.board.calculationFormula; 

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Calculation formula for Internal cabinet type. Internal cabinets are built into a niche with sides not visible from
 * outside.
 */
@NoArgsConstructor
public class InternalCabinetTypeCalcFormula extends AbstractCabinetTypeCalcFormula {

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
     * Base depth for Internal-type boards (sides and wreaths): external depth minus veneer thickness only. Internal
     * cabinets are built into a niche — no front thickness or front shift is subtracted. Shared between
     * {@link #sideDepth} and {@link #wreathDepth}.
     */
    private int boardBaseDepth(CabinetRequest request) {
        return request.getDepth() - veneerThickness();
    }

    @Override
    public int shelfDepth(CabinetRequest request) {
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();
        return wreathDepth(request)
                - shelfCutoutDepth()
                - frontThickness
                - frontShift();
    }

    @Override
    public int frontHeight(CabinetRequest request, int veneersNumber) {
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();
        return frontHeight(request.getHeight(), boardThickness, veneersNumber,
                request.isHanging(), request.isFrontExtended());
    }

    @Override
    public int frontHeight(int externalHeight, int boardThickness, int veneerQuantity, boolean isHanging,
            boolean isFrontExtended) {
        return externalHeight
                - (2 * boardThickness)
                - (2 * spaceBetweenWreathAndFront())
                - veneerAdjustment(veneerQuantity);
    }

    @Override
    public int singleFrontWidth(CabinetRequest request, int veneersNumber) {
        int externalWidth = request.getWidth();
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();

        return externalWidth
                - (2 * boardThickness)
                - (2 * spaceBetweenSideAndFront())
                - veneerAdjustment(veneersNumber);
    }

    @Override
    public int doubleFrontWidth(CabinetRequest request, int veneersNumber) {
        int externalWidth = request.getWidth();
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();

        return (externalWidth
                - (2 * boardThickness)
                - (2 * spaceBetweenSideAndFront())
                - verticallySpaceBetweenTwoFronts()
                - veneerAdjustment(veneersNumber * 2)) / 2;
    }

    @Override
    public int drawerXEqualsFrontHeight(CabinetRequest request, int veneerQuantity) {
        int externalHeight = request.getHeight();
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();
        int drawerQuantity = getDrawerQuantityOrThrow(request);

        return (externalHeight
                - (2 * boardThickness)
                - (2 * spaceBetweenSideAndFront())
                - ((drawerQuantity - 1) * horizontallySpaceBetweenTwoFronts())) / drawerQuantity
                - veneerAdjustment(veneerQuantity * drawerQuantity);
    }
}
