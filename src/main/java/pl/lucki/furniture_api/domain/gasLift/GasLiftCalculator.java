package pl.lucki.furniture_api.domain.gasLift;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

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

    private static final String[][] GTV_STANDARD_TABLE = {
            {TWO_X_60N, TWO_X_80N, TWO_X_60N, TWO_X_80N},   // wysokość do 300
            {ONE_X_80N, TWO_X_50N, TWO_X_80N, TWO_X_100N},  // wysokość do 350
            {TWO_X_50N, TWO_X_60N, TWO_X_100N, TWO_X_120N}, // wysokość do 400
            {TWO_X_60N, TWO_X_80N, TWO_X_120N, EMPTY},             // wysokość do 450
            {TWO_X_80N, TWO_X_100N, TWO_X_150N, EMPTY},            // wysokość do 500
            {TWO_X_80N, TWO_X_120N, TWO_X_180N, EMPTY},            // wysokość do 550
            {TWO_X_100N, TWO_X_120N, EMPTY, EMPTY},                       // wysokość do 600
            {TWO_X_120N, TWO_X_150N, EMPTY, EMPTY},                       // wysokość do 650
    };


    public static LiftComponent calcGTV(int sideWithLifts, int sideLength) {
        int column;
        if (sideWithLifts < 50) {
            throw new GasLiftValidationException(String.format(ERROR_WIDTH_MSG, sideWithLifts));
        } else if (sideWithLifts <= 450) {
            column = 0;
        } else if (sideWithLifts <= 600) {
            column = 1;
        } else if (sideWithLifts <= 900) {
            column = 2;
        } else if (sideWithLifts <= 1200) {
            column = 3;
        } else {
            throw new GasLiftValidationException(String.format(ERROR_WIDTH_MSG, sideWithLifts));
        }

        int row;
        if (sideLength <= 300) {
            row = 0;
        } else if (sideLength <= 350) {
            row = 1;
        } else if (sideLength <= 400) {
            row = 2;
        } else if (sideLength <= 450) {
            row = 3;
        } else if (sideLength <= 500) {
            row = 4;
        } else if (sideLength <= 550) {
            row = 5;
        } else if (sideLength <= 600) {
            row = 6;
        } else if (sideLength <= 650) {
            row = 7;
        } else {
            throw new GasLiftValidationException(String.format(ERROR_HEIGHT_MSG, sideWithLifts));
        }

        String tableElement = GTV_STANDARD_TABLE[row][column];
        if (tableElement.isEmpty()) {
            throw new GasLiftValidationException(String.format(ERROR_MSG, sideLength, sideWithLifts));
        }
        String[] splittedElement = tableElement.split(SPLITTER);

        return LiftComponent.builder()
                .name(LiftType.GTV.name())
                .quantity(Integer.parseInt(splittedElement[0]))
                .force(splittedElement[1])
                .build();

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


