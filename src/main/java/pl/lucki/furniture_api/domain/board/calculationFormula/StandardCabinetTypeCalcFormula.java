package pl.lucki.furniture_api.domain.board.calculationFormula;

import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.EXTENDED_FRONT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.FRONT_SHIFT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_GROOVE_DISTANCE;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_THICKNESS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.VENEER;

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Calculation formula for Standard cabinet type. Standard cabinets have external sides visible from outside.
 */
@NoArgsConstructor
public class StandardCabinetTypeCalcFormula extends AbstractCabinetTypeCalcFormula {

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
            frontHeight += EXTENDED_FRONT.getDistance();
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
