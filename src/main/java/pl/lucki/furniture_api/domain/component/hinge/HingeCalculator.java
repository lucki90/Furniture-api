package pl.lucki.furniture_api.domain.component.hinge;

import java.math.BigDecimal;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.util.BoardWeightCalculator;
import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;

@NoArgsConstructor(access = AccessLevel.NONE)
public class HingeCalculator {

  private static final String ERROR_MSG =
      "Front door is too heavy or too high to fit hinges!|actualWeight=%s|actualHeight=%s";

  /**
   * Hinge quantity thresholds based on door height and weight.
   * Each entry defines: maxHeight (mm), maxWeight (kg), hingeCount
   * Source: Standard furniture industry specifications for Blum hinges
   */
  private record HingeThreshold(int maxHeightMm, int maxWeightKg, int hingeCount) {
    boolean matches(int height, BigDecimal weight) {
      return height <= maxHeightMm && weight.compareTo(BigDecimal.valueOf(maxWeightKg)) <= 0;
    }
  }

  private static final List<HingeThreshold> HINGE_THRESHOLDS = List.of(
      new HingeThreshold(900, 6, 2),   // up to 900mm height, up to 6kg -> 2 hinges
      new HingeThreshold(1500, 12, 3), // up to 1500mm height, up to 12kg -> 3 hinges
      new HingeThreshold(2000, 17, 4), // up to 2000mm height, up to 17kg -> 4 hinges
      new HingeThreshold(2500, 22, 5)  // up to 2500mm height, up to 22kg -> 5 hinges
  );

  /**
   * Calculates the required number of hinges for a door panel.
   *
   * @param sideWithHinges the height of the door (side where hinges are mounted) in mm
   * @param sideLength     the width of the door in mm
   * @param thickness      the board thickness in mm
   * @param materialType   the material type for weight calculation
   * @return the number of hinges required
   * @throws HingeValidationException if the door is too heavy or too high for available hinges
   */
  public static int hingeQuantityCalc(int sideWithHinges, int sideLength, int thickness,
      MaterialTypeEnum materialType) {
    BigDecimal weight = BoardWeightCalculator.calcWeight(sideWithHinges, sideLength, thickness, materialType);
    return calculateHingeCount(weight, sideWithHinges);
  }

  private static int calculateHingeCount(BigDecimal weight, int height) {
    return HINGE_THRESHOLDS.stream()
        .filter(threshold -> threshold.matches(height, weight))
        .findFirst()
        .map(HingeThreshold::hingeCount)
        .orElseThrow(() -> new HingeValidationException(
            String.format(ERROR_MSG, weight, height)));
  }
}
