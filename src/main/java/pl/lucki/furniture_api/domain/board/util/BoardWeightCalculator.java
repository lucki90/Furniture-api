package pl.lucki.furniture_api.domain.board.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@NoArgsConstructor(access = AccessLevel.NONE)
public class BoardWeightCalculator {

    public static BigDecimal calcWeight(int height, int width, int thickness, MaterialTypeEnum materialType) {

        BigDecimal volume = new BigDecimal(thickness).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .multiply(new BigDecimal(width).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
                .multiply(new BigDecimal(height).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        return volume.multiply(MaterialTypeEnum.getDensityByName(materialType));
    }

}
