package pl.lucki.furniture_api.domain.component.gasLift;

import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;

@NoArgsConstructor(access = AccessLevel.NONE)
public class GasLiftCalculator {

  private static final int MIN_DIMENSION = 50;
  private static final int MAX_WIDTH = 1200;
  private static final int MAX_HEIGHT = 650;

  private static final String ERROR_WIDTH_MSG =
      "Front width is too short or too long! Should be between %d and %d mm|actualWidth=%s"
          .formatted(MIN_DIMENSION, MAX_WIDTH, "%s");
  private static final String ERROR_HEIGHT_MSG =
      "Front height is too short or too long! Should be between %d and %d mm|actualHeight=%s"
          .formatted(MIN_DIMENSION, MAX_HEIGHT, "%s");
  private static final String ERROR_MSG =
      "There is no lift that fits your configuration. Width should be between %d and %d mm and height should be between %d and %d mm|actualWidth=%s|actualHeight=%s"
          .formatted(MIN_DIMENSION, MAX_WIDTH, MIN_DIMENSION, MAX_HEIGHT, "%s", "%s");

  private static final String TWO_X_60N = "2;60N";
  private static final String TWO_X_80N = "2;80N";
  private static final String ONE_X_80N = "1;80N";
  private static final String TWO_X_50N = "2;50N";
  private static final String TWO_X_100N = "2;100N";
  private static final String TWO_X_120N = "2;120N";
  private static final String TWO_X_150N = "2;150N";
  private static final String TWO_X_180N = "2;180N";
  private static final String EMPTY = "";
  private static final String SPLITTER = ";";

  // Static TreeMaps for width->column and height->row mapping (initialized once)
  private static final NavigableMap<Integer, Integer> WIDTH_TO_COLUMN = new TreeMap<>(Map.of(
      450, 0,
      600, 1,
      900, 2,
      1200, 3
  ));

  private static final NavigableMap<Integer, Integer> HEIGHT_TO_ROW = new TreeMap<>(Map.of(
      300, 0,
      350, 1,
      400, 2,
      450, 3,
      500, 4,
      550, 5,
      600, 6,
      650, 7
  ));

  //https://www.fermag.pl/dokumenty/images/F/dobor_ilosci_podnosnika_gazowego_nn.pdf
  private static final String[][] GTV_STANDARD_TABLE = {
      {TWO_X_60N, TWO_X_80N, TWO_X_60N, TWO_X_80N},   // height up to 300
      {ONE_X_80N, TWO_X_50N, TWO_X_80N, TWO_X_100N},  // height up to 350
      {TWO_X_50N, TWO_X_60N, TWO_X_100N, TWO_X_120N}, // height up to 400
      {TWO_X_60N, TWO_X_80N, TWO_X_120N, EMPTY},      // height up to 450
      {TWO_X_80N, TWO_X_100N, TWO_X_150N, EMPTY},     // height up to 500
      {TWO_X_80N, TWO_X_120N, TWO_X_180N, EMPTY},     // height up to 550
      {TWO_X_100N, TWO_X_120N, EMPTY, EMPTY},         // height up to 600
      {TWO_X_120N, TWO_X_150N, EMPTY, EMPTY},         // height up to 650
  };

  /**
   * Calculates gas lift component based on front dimensions.
   *
   * @param sideWithHinges  width of the front panel in mm (determines column in table, max 1200mm)
   * @param frontHeight height of the front panel in mm (determines row in table, max 650mm)
   * @return LiftComponent with calculated quantity and force
   */
  public static LiftComponent calcGTV(int sideWithHinges, int frontHeight) {
    int column = getGTVColumn(sideWithHinges);//zalezy od szerokosci frontu
    int row = getGTVRow(frontHeight);//zalezy od wysokosci frontu
    String tableElement = GTV_STANDARD_TABLE[row][column];
    if (tableElement.isEmpty()) {
      throw new GasLiftValidationException(String.format(ERROR_MSG, sideWithHinges, frontHeight));
    }
    String[] splitElement = tableElement.split(SPLITTER);

    return LiftComponent.builder()
        .category(ComponentCategoryEnum.LIFT.name())
        .model(LiftTypeEnum.GTV.name() + "_" + splitElement[1])
        .quantity(Integer.parseInt(splitElement[0]))
        .force(splitElement[1])
        .build();
  }

  private static int getGTVColumn(int frontWidth) {
    if (frontWidth < MIN_DIMENSION) {
      throw new GasLiftValidationException(String.format(ERROR_WIDTH_MSG, frontWidth));
    }

    Map.Entry<Integer, Integer> entry = WIDTH_TO_COLUMN.ceilingEntry(frontWidth);
    if (entry == null) {
      throw new GasLiftValidationException(String.format(ERROR_WIDTH_MSG, frontWidth));
    }

    return entry.getValue();
  }

  private static int getGTVRow(int frontHeight) {
    if (frontHeight < MIN_DIMENSION) {
      throw new GasLiftValidationException(String.format(ERROR_HEIGHT_MSG, frontHeight));
    }

    Map.Entry<Integer, Integer> entry = HEIGHT_TO_ROW.ceilingEntry(frontHeight);
    if (entry == null) {
      throw new GasLiftValidationException(String.format(ERROR_HEIGHT_MSG, frontHeight));
    }

    return entry.getValue();
  }
  //Koncept na wyliczanie sily podnosnika potrzebnej do uchylenia frontu
//    public static BigDecimal calcForceNeededToLift(int height, int width, int boardThickness, MaterialTypeEnum boardMaterial) {
//        //m[kg]
//        BigDecimal weight = BoardWeightCalculator.calcWeight(height, width, boardThickness, boardMaterial);
//        //L[m]
//        BigDecimal mountDistance = BigDecimal.valueOf(height).divide(BigDecimal.valueOf(1000), 3, RoundingMode.HALF_UP)
//                .multiply(BigDecimal.valueOf(2))
//                .divide(BigDecimal.valueOf(3), 3, RoundingMode.HALF_UP);
//        //G[N]
//        BigDecimal weightInNewtons = weight.multiply(BigDecimal.valueOf(9.81));
//        //angle value
//        double sin = Math.sin(Math.toRadians(45));
//        //marginOfError
//        BigDecimal marginOfError= BigDecimal.valueOf(1.15);
//        //formula: ((G*L)/(sin(angle)))*1.15 -- Force in newtons needed to lift board in right angle
//        return weightInNewtons.multiply(mountDistance)
//                .divide(BigDecimal.valueOf(sin), 3, RoundingMode.HALF_UP)
//                .multiply(marginOfError);
//    }

}
