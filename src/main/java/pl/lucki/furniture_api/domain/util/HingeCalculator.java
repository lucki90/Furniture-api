package pl.lucki.furniture_api.domain.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@NoArgsConstructor(access = AccessLevel.NONE)
public class HingeCalculator {

    public static int hingeQuantityCalc(BigDecimal height, BigDecimal width, BigDecimal thickness, MaterialTypeEnum materialType) {
        BigDecimal density = MaterialTypeEnum.getDensityByName(materialType);
        BigDecimal volume = thickness.divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP)
                .multiply(width.divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP))
                .multiply(height.divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP));
        BigDecimal weight = volume.multiply(density);

        return howManyHingeDependsOnWeight(weight, height);
    }

    private static int howManyHingeDependsOnWeight(BigDecimal weight, BigDecimal height) {
        if (isQualified(weight, height, BigDecimal.valueOf(90), BigDecimal.valueOf(6))
        ) {
            return 2;
        } else if (isQualified(weight, height, BigDecimal.valueOf(150), BigDecimal.valueOf(12))) {
            return 3;
        } else if (isQualified(weight, height, BigDecimal.valueOf(200), BigDecimal.valueOf(17))) {
            return 4;
        } else if (isQualified(weight, height, BigDecimal.valueOf(250), BigDecimal.valueOf(22))) {
            return 5;
        } else {
            return 0;
        }

    }

    private static boolean isQualified(BigDecimal weight, BigDecimal height, BigDecimal maxWeight, BigDecimal maxHeight) {
        return height.compareTo(maxWeight) <= 0 && weight.compareTo(maxHeight) < 0;
    }

}
