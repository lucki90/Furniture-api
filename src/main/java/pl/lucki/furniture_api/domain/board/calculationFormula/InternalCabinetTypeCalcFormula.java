package pl.lucki.furniture_api.domain.board.calculationFormula;

import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_GROOVE_DISTANCE;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_THICKNESS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.VENEER;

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
        int externalDepth = request.getDepth();
        boolean needBacks = request.isNeedBacks();

        int boardDepth = externalDepth - VENEER.getDistance();

        if (needBacks && !(request.isHangingOnRail() || request.isBackInGroove())) {
            return boardDepth - HDF_THICKNESS.getDistance();
        }
        return boardDepth;
    }

    @Override
    public int wreathDepth(CabinetRequest request) {
        int externalDepth = request.getDepth();
        boolean needBacks = request.isNeedBacks();

        int boardDepth = externalDepth - VENEER.getDistance();

        if (needBacks) {
            if (request.isBackInGroove() || request.isHangingOnRail()) {
                return boardDepth - HDF_GROOVE_DISTANCE.getDistance();
            }
            return boardDepth - HDF_THICKNESS.getDistance();
        }
        return boardDepth;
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
