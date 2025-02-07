package pl.lucki.furniture_api.domain.component.gasLift;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;

import java.util.Map;
import java.util.TreeMap;

@NoArgsConstructor(access = AccessLevel.NONE)
public class GasLiftCalculator {

    private static final String ERROR_WIDTH_MSG = "Front width are too short or too long! Should be between 50 and 1200 mm|actualWidth=%s";
    private static final String ERROR_HEIGHT_MSG = "Front height are too short or too long! Should be between 50 and 650 mm|actualHeight=%s";
    private static final String ERROR_MSG = "There are no lift that fit to your configuration. Width Should be between 50 and 1200 mm and height should be between 50 and 650 mm|actualWidth=%s|actualHeight=%s";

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

    //https://www.fermag.pl/dokumenty/images/F/dobor_ilosci_podnosnika_gazowego_nn.pdf
    private static final String[][] GTV_STANDARD_TABLE = {
            {TWO_X_60N, TWO_X_80N, TWO_X_60N, TWO_X_80N},   // wysokość do 300
            {ONE_X_80N, TWO_X_50N, TWO_X_80N, TWO_X_100N},  // wysokość do 350
            {TWO_X_50N, TWO_X_60N, TWO_X_100N, TWO_X_120N}, // wysokość do 400
            {TWO_X_60N, TWO_X_80N, TWO_X_120N, EMPTY},      // wysokość do 450
            {TWO_X_80N, TWO_X_100N, TWO_X_150N, EMPTY},     // wysokość do 500
            {TWO_X_80N, TWO_X_120N, TWO_X_180N, EMPTY},     // wysokość do 550
            {TWO_X_100N, TWO_X_120N, EMPTY, EMPTY},         // wysokość do 600
            {TWO_X_120N, TWO_X_150N, EMPTY, EMPTY},         // wysokość do 650
    };

    public static LiftComponent calcGTV(int sideWithLifts, int sideLength) {
        int column = getGTVColumn(sideWithLifts);
        int row = getGTVRow(sideLength);
        String tableElement = GTV_STANDARD_TABLE[row][column];
        if (tableElement.isEmpty()) {
            throw new GasLiftValidationException(String.format(ERROR_MSG, sideLength, sideWithLifts));
        }
        String[] splittedElement = tableElement.split(SPLITTER);

        return LiftComponent.builder()
                .category(ComponentCategoryEnum.LIFT.getKey())
                .model(LiftTypeEnum.GTV.name() + "_" + splittedElement[1])
                .quantity(Integer.parseInt(splittedElement[0]))
                .force(splittedElement[1])
                .build();
    }

    private static int getGTVColumn(int sideWithLifts) {
        if (sideWithLifts < 50) {
            throw new GasLiftValidationException(String.format(ERROR_WIDTH_MSG, sideWithLifts));
        }

        Integer column = new TreeMap<>(Map.of(
                450, 0,
                600, 1,
                900, 2,
                1200, 3
        )).ceilingEntry(sideWithLifts).getValue();
        if (column == null) {
            throw new GasLiftValidationException(String.format(ERROR_WIDTH_MSG, sideWithLifts));
        }

        return column;
    }

    private static int getGTVRow(int sideLength) {
        if (sideLength < 50) {
            throw new GasLiftValidationException(String.format(ERROR_HEIGHT_MSG, sideLength));
        }

        Map.Entry<Integer, Integer> columnMap = new TreeMap<>(Map.of(
                300, 0,
                350, 1,
                400, 2,
                450, 3,
                500, 4,
                550, 5,
                600, 6,
                650, 7
        )).ceilingEntry(sideLength);
        if (columnMap == null) {
            throw new GasLiftValidationException(String.format(ERROR_HEIGHT_MSG, sideLength));
        }

        return columnMap.getValue();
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


