package pl.lucki.furniture_api.domain.hinge;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.util.MaterialTypeEnum;

import java.math.BigDecimal;
import java.math.RoundingMode;

@NoArgsConstructor(access = AccessLevel.NONE)
public class HingeCalculator {

    private static final String ERROR_MSG = "Front door are too heavy or too high to fit hinges!|actualWeight=%s|actualHeight=%s";

    public static int hingeQuantityCalc(int height, int width, int thickness, MaterialTypeEnum materialType) {
        BigDecimal density = MaterialTypeEnum.getDensityByName(materialType);
        BigDecimal volume = new BigDecimal(thickness).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .multiply(new BigDecimal(width).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
                .multiply(new BigDecimal(height).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        int weight = volume.multiply(density).intValue();

        return howManyHingeDependsOnWeight(weight, height);
    }

    private static int howManyHingeDependsOnWeight(int weight, int height) {
        if (isQualified(weight, height, 900, 6)) {
            return 2;
        } else if (isQualified(weight, height, 1500, 12)) {
            return 3;
        } else if (isQualified(weight, height, 2000, 17)) {
            return 4;
        } else if (isQualified(weight, height, 2500, 22)) {
            return 5;
        }
        throw new HingeValidationException(String.format(ERROR_MSG, weight, height));
    }

    private static boolean isQualified(int weight, int height, int maxHeight, int maxWeight) {
        return height <= maxHeight && weight <= maxWeight;
    }

}
