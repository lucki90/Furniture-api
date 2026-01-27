package pl.lucki.furniture_api.domain.board.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.NONE)
public class BoardWeightCalculator {

  private static final BigDecimal MILLIMETERS_IN_DECIMETERS = BigDecimal.valueOf(1000);
  private static final int SCALE = 6;
  private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
  private static final int OUTPUT_SCALE = 3;

  private static final String ERR_NULL_MATERIAL = "materialType|null";
  private static final String ERR_NON_POSITIVE_DIMENSION = "dimension|<=0";
  private static final String ERR_NULL_DENSITY = "density|null";

  public static BigDecimal calcWeight(int height, int width, int thickness, MaterialTypeEnum materialType) {
    Objects.requireNonNull(materialType, ERR_NULL_MATERIAL);
    if (height <= 0 || width <= 0 || thickness <= 0) {
      throw new IllegalArgumentException(ERR_NON_POSITIVE_DIMENSION);
    }

    BigDecimal thicknessDm = BigDecimal.valueOf(thickness).divide(MILLIMETERS_IN_DECIMETERS, SCALE, ROUNDING);
    BigDecimal widthDm = BigDecimal.valueOf(width).divide(MILLIMETERS_IN_DECIMETERS, SCALE, ROUNDING);
    BigDecimal heightDm = BigDecimal.valueOf(height).divide(MILLIMETERS_IN_DECIMETERS, SCALE, ROUNDING);
    BigDecimal volume = thicknessDm.multiply(widthDm).multiply(heightDm);
    BigDecimal density = MaterialTypeEnum.getDensityByType(materialType);

    Objects.requireNonNull(density, ERR_NULL_DENSITY);

    return volume.multiply(density).setScale(OUTPUT_SCALE, ROUNDING);
  }

}
