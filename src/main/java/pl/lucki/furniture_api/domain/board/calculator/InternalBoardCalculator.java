package pl.lucki.furniture_api.domain.board.calculator;

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;

import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.FRONT_SHIFT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_BORDER_DISTANCE;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_GROOVE_17;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_GROOVE_DISTANCE;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_THICKNESS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SHELF_CUTOUT_DEPTH;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SHELF_CUTOUT_WIDTH;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_SIDE_AND_FRONT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_TWO_DRAWERS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_TWO_FRONTS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_WREATH_AND_FRONT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.VENEER;

@NoArgsConstructor
public class InternalBoardCalculator implements BoardCalculatorInterface {

    //wymiary wewnetrzne
    @Override
    public int internalWidth(CabinetRequest request) {
        int externalWidth = request.getWidth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        return externalWidth - (2 * thickness);
    }

    @Override
    public int internalHeight(CabinetRequest request) {
        int externalHeight = request.getHeight();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();
        return externalHeight - (2 * thickness);
    }

    @Override
    public int internalDepth(CabinetRequest request) {
        int externalDepth = request.getDepth();
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();
        boolean needBacks = request.isNeedBacks();

        int internalDepth = externalDepth
                - frontThickness
                - FRONT_SHIFT.getDistance();
        if (needBacks) {
            if (request.isBackInGroove() || request.isHangingOnRail()) {
                return internalDepth - HDF_GROOVE_DISTANCE.getDistance();
            }
            return internalDepth - HDF_THICKNESS.getDistance();
        }
        return internalDepth;
    }

    //bok szafki
    public int sideHeight(CabinetRequest request) {
        return request.getHeight() - (VENEER.getDistance() * 2);
    }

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

    //wieniec
    @Override
    public int wreathWidth(CabinetRequest request) {
        int externalWidth = request.getWidth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        return externalWidth - (2 * thickness);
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

    //polka
    @Override
    public int shelfWidth(CabinetRequest request) {
        return wreathWidth(request)
                - SHELF_CUTOUT_WIDTH.getDistance();
    }

    @Override
    public int shelfDepth(CabinetRequest request) {
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();

        return wreathDepth(request)
                - SHELF_CUTOUT_DEPTH.getDistance()
                - frontThickness
                - FRONT_SHIFT.getDistance();
    }

    //front
    @Override
    public int frontHeight(CabinetRequest request, int veneersNumber) {
        return request.getHeight()
                - (2 * request.getMaterialRequest().getBoxBoardThickness())
                - (2 * SPACE_BETWEEN_WREATH_AND_FRONT.getDistance())
                - (VENEER.getDistance() * veneersNumber);
    }

    // 1 front
    @Override
    public int singleFrontWidth(CabinetRequest request, int veneersNumber) {
        int externalWidth = request.getWidth();
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();

        return externalWidth
                - (2 * boardThickness)
                - (2 * SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                - (VENEER.getDistance() * veneersNumber);
    }

    //2 fronty
    @Override
    public int doubleFrontWidth(CabinetRequest request, int veneersNumber) {
        int externalWidth = request.getWidth();
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();

        return (externalWidth
                - (2 * boardThickness)
                - (2 * SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                - (SPACE_BETWEEN_TWO_FRONTS.getDistance())
                - (VENEER.getDistance() * veneersNumber * 2)) / 2;
    }

    // szuflada
    @Override
    public int totalDrawerFrontsHeight(CabinetRequest request, int veneerQuantity) {
        int externalHeight = request.getHeight();
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();
        int drawerQuantity = request.getDrawerQuantity();
        return (externalHeight
                - (2 * boardThickness)
                - (2 * SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                - ((drawerQuantity - 1) * SPACE_BETWEEN_TWO_DRAWERS.getDistance())) / drawerQuantity
                - (VENEER.getDistance() * veneerQuantity * drawerQuantity);
    }

    @Override
    public int backWidthHDF(CabinetRequest request) {
        if (request.isBackInGroove() || request.isHangingOnRail()) {
            return wreathWidth(request) + HDF_GROOVE_17.getDistance();
        }
        return request.getWidth() - HDF_BORDER_DISTANCE.getDistance();
    }

    @Override
    public int backHeightHDF(CabinetRequest request) {
        return request.getWidth() - HDF_BORDER_DISTANCE.getDistance();
    }

}
