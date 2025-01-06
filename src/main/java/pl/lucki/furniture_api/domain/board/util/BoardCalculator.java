package pl.lucki.furniture_api.domain.board.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.FRONT_SHIFT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_BORDER_DISTANCE;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_THICKNESS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SHELF_CUTOUT_DEPTH;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SHELF_CUTOUT_WIDTH;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_SIDE_AND_FRONT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_TWO_FRONTS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.VENEER;

@NoArgsConstructor(access = AccessLevel.NONE)
public class BoardCalculator {

    public static int calcSideHeight(int externalHeight, int veneersNumber) {
        return externalHeight - (VENEER.getDistance() * veneersNumber);
    }

    public static int calcSideDepth(int externalDepth, int veneersNumber, boolean needBacks) {
        int sideDepth = externalDepth - (VENEER.getDistance() * veneersNumber);
        if (needBacks) {
            return sideDepth - HDF_THICKNESS.getDistance();
        }
        return sideDepth;
    }

    public static int calcWreathWidth(int externalWidth, int thickness, int veneersNumber) {
        return externalWidth - (2 * thickness) - (veneersNumber * VENEER.getDistance());
    }

    public static int calcInternalWidth(int externalWidth, int thickness) {
        return externalWidth - (2 * thickness);
    }

    public static int calcInternalDepth(int externalDepth, int frontThickness, boolean needBacks) {
        return calcWreathDepth(externalDepth, 0, needBacks) - frontThickness;
    }

    public static int calcWreathDepth(int externalDepth, int veneersNumber, boolean needBacks) {
        int wreathDepth = externalDepth - (VENEER.getDistance() * veneersNumber);
        return needBacks ? wreathDepth - HDF_THICKNESS.getDistance() : wreathDepth;
    }

    public static int calcInternalShelfWidth(int externalWidth, int thickness, int veneersNumber) {
        return calcWreathWidth(externalWidth, thickness, veneersNumber) - SHELF_CUTOUT_WIDTH.getDistance();
    }

    public static int calcInternalShelfDepth(int externalDepth, int thickness, int veneersNumber, boolean needBacks) {
        return calcWreathDepth(externalDepth, veneersNumber, needBacks)
                - SHELF_CUTOUT_DEPTH.getDistance()
                - (thickness + FRONT_SHIFT.getDistance());
    }

    public static int calcInternalFrontHeight(int externalHeight, int thickness, int veneersNumber) {
        return externalHeight
                - (2 * thickness)
                - (2 * SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                - (VENEER.getDistance() * veneersNumber);
    }//200-36=164 -> -6mm -> 158 ->

    public static int calcInternalDrawerFrontHeight(int externalHeight, int thickness, int veneersNumber, int drawerQuantity) {
        return (externalHeight
                - (2 * thickness)
                - (2 * SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                - ((drawerQuantity - 1) + SPACE_BETWEEN_TWO_FRONTS.getDistance())) / drawerQuantity
                - (VENEER.getDistance() * veneersNumber);
    }

    public static int calcInternalSingleFrontWidth(int externalWidth, int thickness, int veneersNumber) {
        return externalWidth
                - (2 * thickness)
                - (2 * SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                - (VENEER.getDistance() * veneersNumber);
    }

    public static int calcInternalDoubleFrontWidth(int externalWidth, int thickness, int veneersNumber) {
        return (externalWidth
                - (2 * thickness)
                - (2 * SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                - (SPACE_BETWEEN_TWO_FRONTS.getDistance())
                - (VENEER.getDistance() * veneersNumber)) / 2;
    }

    public static int calcBackHDF(int externalHeight) {
        return externalHeight - HDF_BORDER_DISTANCE.getDistance();
    }

}
