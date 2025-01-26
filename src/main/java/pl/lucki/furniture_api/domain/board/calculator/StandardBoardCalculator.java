package pl.lucki.furniture_api.domain.board.calculator;

import lombok.NoArgsConstructor;

import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.FRONT_SHIFT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_BORDER_DISTANCE;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_THICKNESS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SHELF_CUTOUT_DEPTH;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SHELF_CUTOUT_WIDTH;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_SIDE_AND_FRONT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_TWO_DRAWERS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_TWO_FRONTS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_WREATH_AND_FRONT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.VENEER;

@NoArgsConstructor
public class StandardBoardCalculator implements BoardCalculatorInterface {

    //wewnetrze wymiary
    @Override
    public int internalWidth(int externalWidth, int thickness) {
        return externalWidth - (2 * thickness);
    }

    @Override
    public int internalHeight(int externalHeight, int thickness) {
        return externalHeight - (2 * thickness);
    }

    @Override
    public int internalDepth(int externalDepth, int frontThickness, boolean needBacks) {
        int internalDepth = externalDepth - frontThickness - FRONT_SHIFT.getDistance();

        if (needBacks) {
            //todo zmienic jesli hdf we wcieciu + dodac flage czyWeWcieciu,
            // jesli true to odjac przesuniecie - w glebokosci plyty wtedy nie odejmujemy grubosci hdf
            return internalDepth - HDF_THICKNESS.getDistance();
        }
        return internalDepth;
    }

    // wspolna czesc - bok i wieniec maja taka sama glebokosc
    private int boardDepth(int externalDepth, int frontThickness, boolean needBacks) {
        int boardDepth = externalDepth - frontThickness - FRONT_SHIFT.getDistance()
                - VENEER.getDistance();
        if (needBacks) {
            return boardDepth - HDF_THICKNESS.getDistance();
        }

        return boardDepth;
    }

    //bok szafki
    @Override
    public int sideHeight(int externalHeight) {
        return externalHeight - (VENEER.getDistance() * 2);
    }

    @Override
    public int sideDepth(int externalDepth, int frontThickness, boolean needBacks) {
        return boardDepth(externalDepth, frontThickness, needBacks);
    }

    //wieniec
    @Override
    public int wreathWidth(int externalWidth, int thickness) {
        return externalWidth - (2 * thickness);
    }

    @Override
    public int wreathDepth(int externalDepth, int frontThickness, boolean needBacks) {
        return boardDepth(externalDepth, frontThickness, needBacks);
    }

    //polka
    @Override
    public int shelfWidth(int externalWidth, int thickness) {
        return wreathWidth(externalWidth, thickness)
                - SHELF_CUTOUT_WIDTH.getDistance();
    }

    @Override
    public int shelfDepth(int externalDepth, int frontThickness, boolean needBacks) {
        return wreathDepth(externalDepth, frontThickness, needBacks)
                - SHELF_CUTOUT_DEPTH.getDistance();
    }

    //fronty
    //wspolna wysokosc dla drzwiczek
    private int frontDoorHeight(int externalHeight, int veneersNumber) {
        return externalHeight
                - (2 * SPACE_BETWEEN_WREATH_AND_FRONT.getDistance())
                - (VENEER.getDistance() * veneersNumber);
    }

    // 1 front
    @Override //boxThickness=0 always
    public int frontHeight(int externalHeight, int boxThickness, int veneersNumber) {
        return frontDoorHeight(externalHeight, veneersNumber);
    }

    @Override//boxThickness=0
    public int singleFrontWidth(int externalWidth, int boxThickness, int veneersNumber) {
        return externalWidth
                - (2 * SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                - (VENEER.getDistance() * veneersNumber);
    }

    // 2 fronty
    @Override//boxThickness=0
    public int doubleFrontWidth(int externalWidth, int boxThickness, int veneersNumber) {
        return (externalWidth
                - (2 * SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                - SPACE_BETWEEN_TWO_FRONTS.getDistance()
                - (VENEER.getDistance() * veneersNumber * 2)) / 2;
    }

    // szuflada
    @Override//boxThickness=0
    public int totalDrawerFrontsHeight(int externalHeight, int boxThickness,
                                       int veneersNumber, int drawerQuantity) {
        return (externalHeight
                - (2 * SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                - ((drawerQuantity - 1) * SPACE_BETWEEN_TWO_DRAWERS.getDistance())) / drawerQuantity
                - (VENEER.getDistance() * veneersNumber * drawerQuantity);
    }

    @Override
    public int backHDF(int external) {
        return external - HDF_BORDER_DISTANCE.getDistance();
    }

}
