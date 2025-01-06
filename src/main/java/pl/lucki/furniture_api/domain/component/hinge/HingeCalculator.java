package pl.lucki.furniture_api.domain.component.hinge;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.util.BoardWeightCalculator;
import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;

import java.math.BigDecimal;

@NoArgsConstructor(access = AccessLevel.NONE)
public class HingeCalculator {

    private static final String ERROR_MSG = "Front door are too heavy or too high to fit hinges!|actualWeight=%s|actualHeight=%s";

    public static int hingeQuantityCalc(int sideWithHinges, int sideLength, int thickness, MaterialTypeEnum materialType) {
        BigDecimal weight = BoardWeightCalculator.calcWeight(sideWithHinges, sideLength, thickness, materialType);
        return howManyHingeDependsOnWeight(weight, sideWithHinges);
    }

    private static int howManyHingeDependsOnWeight(BigDecimal weight, int height) {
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

    private static boolean isQualified(BigDecimal weight, int height, int maxHeight, int maxWeight) {
        return height <= maxHeight && weight.compareTo(BigDecimal.valueOf(maxWeight)) <= 0;
    }

}
