//package pl.lucki.furniture_api.domain.util;
//
//import org.junit.jupiter.api.Test;
//
//import java.math.BigDecimal;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//class BoardCalculatorTest {
//
//    @Test
//    void testCalcSideHeight() {
//        BigDecimal externalDimension = new BigDecimal("10.0");
//        int veneersNumber = 2;
//        BigDecimal expected = new BigDecimal("9.8"); // 10.0 - (0.1 * 2)
//        BigDecimal result = BoardCalculator.calcSideHeight(externalDimension, veneersNumber);
//        assertEquals(expected, result);
//    }
//
//    @Test
//    void testCalcWreathWidth() {
//        BigDecimal externalWidth = new BigDecimal("40.0");
//        int veneersNumber = 0;
//        BigDecimal expected = new BigDecimal("36.4"); // 40.0 - (2 * 1.8) - (0 * 0.1)
//        BigDecimal result = BoardCalculator.calcWreathWidth(externalWidth, BigDecimal.valueOf(1.8), veneersNumber);
//        assertEquals(expected, result);
//    }
//
//
//    @Test
//    void testCalcWreathDepth2() {
//        BigDecimal externalDepth = new BigDecimal("30.0");
//        int veneersNumber = 2;
//        BigDecimal expected = new BigDecimal("29.8"); // 30.0 - (0.1 * 2)
//        BigDecimal result = BoardCalculator.calcWreathDepth(externalDepth, veneersNumber, false);
//        assertEquals(expected, result);
//    }
//
//    @Test
//    void testCalcInternalShelfWidth() {
//        BigDecimal externalWidth = new BigDecimal("40.0");
//        int veneersNumber = 0;
//        BigDecimal expected = new BigDecimal("36.3");
//        BigDecimal result = BoardCalculator.calcInternalShelfWidth(externalWidth, BigDecimal.valueOf(1.8), veneersNumber);
//        assertEquals(expected, result);
//    }
//
//    @Test
//    void testCalcInternalShelfWidth2() {
//        BigDecimal externalWidth = new BigDecimal("40.0");
//        int veneersNumber = 2;
//        BigDecimal expected = new BigDecimal("36.1"); // (40.0 - 2 * 1.8 - 2 * 0.1) - 0.1
//        BigDecimal result = BoardCalculator.calcInternalShelfWidth(externalWidth, BigDecimal.valueOf(1.8), veneersNumber);
//        assertEquals(expected, result);
//    }
//
//    @Test
//    void testCalcInternalShelfDepth() {
//        BigDecimal externalDepth = new BigDecimal("30.0");
//        int veneersNumber = 1;
//        BigDecimal expected = new BigDecimal("27.7"); // (30.0 - 0.1 * 1 - 0.2) - 2.0
//        BigDecimal result = BoardCalculator.calcInternalShelfDepth(externalDepth, BigDecimal.valueOf(1.8), veneersNumber, false);
//        assertEquals(expected, result);
//    }
//
//    @Test
//    void testCalcInternalFrontHeight() {
//        BigDecimal externalHeight = new BigDecimal("60.0");
//        int veneersNumber = 2;
//        BigDecimal expected = new BigDecimal("55.6");
//        BigDecimal result = BoardCalculator.calcInternalFrontHeight(externalHeight, BigDecimal.valueOf(1.8), veneersNumber);
//        assertEquals(expected, result);
//    }
//
//    @Test
//    void testCalcInternalSingleFrontWidth() {
//        BigDecimal zewSzerokosc = new BigDecimal("40.0");
//        int veneersNumber = 2;
//        BigDecimal expected = new BigDecimal("35.6");
//        BigDecimal result = BoardCalculator.calcInternalSingleFrontWidth(zewSzerokosc, BigDecimal.valueOf(1.8), veneersNumber);
//        assertEquals(expected, result);
//    }
//
//    @Test
//    void testCalcInternalDoubleFrontWidth() {
//        BigDecimal zewSzerokosc = new BigDecimal("93.6");
//        int veneersNumber = 2; // 3,6 + 0,6 + 0,2 + 0,2 = 4,6 =  40-4,6 = 35,4
//        BigDecimal expected = new BigDecimal("44.5"); // Divide by 2 and subtract other dimensions
//        BigDecimal result = BoardCalculator.calcInternalDoubleFrontWidth(zewSzerokosc, BigDecimal.valueOf(1.8), veneersNumber);
//        assertEquals(expected, result);
//    }
//}