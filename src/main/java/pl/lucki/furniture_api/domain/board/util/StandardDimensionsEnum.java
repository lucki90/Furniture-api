package pl.lucki.furniture_api.domain.board.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum StandardDimensionsEnum {
    THIN_BOARD_THICKNESS(16),
    HDF_THICKNESS(3),
    HDF_GROOVE_DISTANCE(20),
    HDF_GROOVE_DEPTH(10),
    HDF_GROOVE_17(17),
    HDF_BORDER_DISTANCE(5),
    STANDARD_BOARD_THICKNESS(18),
    FRONT_SHIFT(2),
    EXTENDED_FRONT(23),
    VENEER(1),
    SPACE_BETWEEN_SIDE_AND_FRONT(2),
    SPACE_BETWEEN_WREATH_AND_FRONT(3),
    SPACE_BETWEEN_TWO_FRONTS(2),
    SPACE_BETWEEN_TWO_DRAWERS(3),
    SHELF_CUTOUT_WIDTH(1),
    SHELF_CUTOUT_DEPTH(2);

    /**
     * distance value in mm
     */
    private final int distance;

}

