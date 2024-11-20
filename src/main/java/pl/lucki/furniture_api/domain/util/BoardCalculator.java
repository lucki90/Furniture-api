package pl.lucki.furniture_api.domain.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.FRONT_SHIFT;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.HDF_BORDER_DISTANCE;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.HDF_THICKNESS;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.SHELF_CUTOUT_DEPTH;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.SHELF_CUTOUT_WIDTH;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.SPACE_BETWEEN_SIDE_AND_FRONT;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.SPACE_BETWEEN_TWO_FRONTS;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.VENEER;

@NoArgsConstructor(access = AccessLevel.NONE)
public class BoardCalculator {

    public static BigDecimal calcSideHeight(BigDecimal externalHeight, int veneersNumber) {
        return externalHeight.subtract(VENEER.getDistance()
                .multiply(BigDecimal.valueOf(veneersNumber)));
    }

    public static BigDecimal calcSideDepth(BigDecimal externalDepth, int veneersNumber, boolean needBacks) {
        BigDecimal sideDepth = externalDepth.subtract(VENEER.getDistance()
                .multiply(BigDecimal.valueOf(veneersNumber)));
        if (needBacks) {
            return sideDepth.subtract(HDF_THICKNESS.getDistance());
        }
        return sideDepth;
    }

    public static BigDecimal calcWreathWidth(BigDecimal externalWidth, BigDecimal thickness, int veneersNumber) {
        return externalWidth.subtract(thickness.multiply(BigDecimal.valueOf(2)))
                .subtract(BigDecimal.valueOf(veneersNumber).multiply(VENEER.getDistance()));
    }

    public static BigDecimal calcWreathDepth(BigDecimal externalDepth, int veneersNumber, boolean needBacks) {
        BigDecimal wreathDepth = externalDepth.subtract(VENEER.getDistance()
                .multiply(BigDecimal.valueOf(veneersNumber)));
        if (needBacks) {
            return wreathDepth.subtract(HDF_THICKNESS.getDistance());
        }
        return wreathDepth;
    }

    public static BigDecimal calcInternalShelfWidth(BigDecimal externalWidth, BigDecimal thickness, int veneersNumber) {
        return calcWreathWidth(externalWidth, thickness, veneersNumber)
                .subtract(SHELF_CUTOUT_WIDTH.getDistance());
    }

    public static BigDecimal calcInternalShelfDepth(BigDecimal externalDepth, BigDecimal thickness, int veneersNumber, boolean needBacks) {
        return calcWreathDepth(externalDepth, veneersNumber, needBacks)
                .subtract(SHELF_CUTOUT_DEPTH.getDistance())
                .subtract(thickness.add(FRONT_SHIFT.getDistance()));
    }

    public static BigDecimal calcInternalFrontHeight(BigDecimal externalHeight, BigDecimal thickness, int veneersNumber) {
        return externalHeight
                .subtract(BigDecimal.valueOf(2).multiply(thickness))
                .subtract(BigDecimal.valueOf(2).multiply(SPACE_BETWEEN_SIDE_AND_FRONT.getDistance()))
                .subtract(BigDecimal.valueOf(veneersNumber).multiply(VENEER.getDistance()));
    }

    public static BigDecimal calcInternalSingleFrontWidth(BigDecimal externalWidth, BigDecimal thickness, int veneersNumber) {
        return externalWidth
                .subtract(BigDecimal.valueOf(2).multiply(thickness))
                .subtract(BigDecimal.valueOf(2).multiply(SPACE_BETWEEN_SIDE_AND_FRONT.getDistance()))
                .subtract(BigDecimal.valueOf(veneersNumber).multiply(VENEER.getDistance()));
    }

    public static BigDecimal calcInternalDoubleFrontWidth(BigDecimal externalWidth, BigDecimal thickness, int veneersNumber) {
        return externalWidth
                .subtract(thickness.multiply(BigDecimal.valueOf(2)))
                .subtract(SPACE_BETWEEN_SIDE_AND_FRONT.getDistance().multiply(BigDecimal.valueOf(2)))
                .subtract(SPACE_BETWEEN_TWO_FRONTS.getDistance())
                .subtract(BigDecimal.valueOf(veneersNumber).multiply(VENEER.getDistance()))
                .divide(BigDecimal.valueOf(2), RoundingMode.HALF_DOWN);
    }

    public static BigDecimal calcBackHDF(BigDecimal externalHeight) {
        return externalHeight.subtract(HDF_BORDER_DISTANCE.getDistance());
    }

}
