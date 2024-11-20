package pl.lucki.furniture_api.domain.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public enum StandardDimensionsEnum {//wartosci w cm
    THIN_BOARD_THICKNESS(new BigDecimal("1.6")),
    HDF_THICKNESS(new BigDecimal("0.3")),
    HDF_BORDER_DISTANCE(new BigDecimal("0.6")),
    STANDARD_BOARD_THICKNESS(new BigDecimal("1.8")),
    FRONT_SHIFT(new BigDecimal("0.2")),
    VENEER(new BigDecimal("0.1")),
    SPACE_BETWEEN_SIDE_AND_FRONT(new BigDecimal("0.3")),
    SPACE_BETWEEN_TWO_FRONTS(new BigDecimal("0.2")),
    SHELF_CUTOUT_WIDTH(new BigDecimal("0.1")),
    SHELF_CUTOUT_DEPTH(new BigDecimal("0.2"));

    private final BigDecimal distance;

}
