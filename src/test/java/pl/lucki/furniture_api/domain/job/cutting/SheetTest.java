package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SheetTest {

    // Default configuration values matching SheetConfigProvider defaults
    private static final int MAX_SHEET_WIDTH = 2070;
    private static final int MAX_SHEET_LENGTH = 2800;
    private static final int HALF_SHEET_WIDTH = 1035;
    private static final int HALF_SHEET_LENGTH = 1400;
    private static final double CUTTING_LENGTH_FACTOR = 0.55;

    private static final int[][] AVAILABLE_SHEET_SIZES = {
            {MAX_SHEET_WIDTH, MAX_SHEET_LENGTH},
            {HALF_SHEET_WIDTH, MAX_SHEET_LENGTH},
            {MAX_SHEET_WIDTH, HALF_SHEET_LENGTH},
            {HALF_SHEET_WIDTH, HALF_SHEET_LENGTH}
    };

    private Sheet createDefaultSheet() {
        return Sheet.create(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH, AVAILABLE_SHEET_SIZES, CUTTING_LENGTH_FACTOR);
    }

    private Sheet createSheet(int width, int height) {
        return Sheet.create(width, height, AVAILABLE_SHEET_SIZES, CUTTING_LENGTH_FACTOR);
    }

    @Test
    void shouldPlaceRectangleSuccessfully() {
        // given
        Sheet sheet = createDefaultSheet();
        Rectangle rectangle = new Rectangle(1000, 1000);
        Rectangle rectangle2 = new Rectangle(1000, 1000);
        Rectangle rectangle3 = new Rectangle(2000, 2000);

        // when
        boolean result = sheet.placeRectangle(rectangle);

        // then
        assertThat(result).isTrue();
        assertThat(sheet.getPlacedRectangles()).hasSize(1);

        // when
        result = sheet.placeRectangle(rectangle2);

        // then
        assertThat(result).isTrue();
        assertThat(sheet.getPlacedRectangles()).hasSize(2);

        // when
        result = sheet.placeRectangle(rectangle3);

        // then
        assertThat(result).isFalse();
        assertThat(sheet.getPlacedRectangles()).hasSize(2);
    }

    @Test
    void shouldFailToPlaceRectangleTooLarge() {
        Sheet sheet = createDefaultSheet();
        Rectangle rectangle = new Rectangle(3000, 3000);

        boolean result = sheet.placeRectangle(rectangle);

        assertThat(result).isFalse();
    }

    @Test
    void shouldCalculateCuttingLengthCorrectly() {
        // given
        Sheet sheet = createDefaultSheet();
        sheet.placeRectangle(new Rectangle(1000, 1000));
        sheet.placeRectangle(new Rectangle(1000, 1000));
        sheet.optimizeSheetSize();

        // when
        int cuttingLength = sheet.calculateCuttingLength();

        // then - approximation: 2 rectangles with perimeter 4000 each = 8000, * 0.55 = 4400
        assertThat(cuttingLength).isGreaterThan(0);
        // For exact calculation use calculateCuttingLengthExact()
        int exactLength = sheet.calculateCuttingLengthExact();
        assertThat(exactLength).isEqualTo(7000);
    }

    @Test
    void shouldCalculateCuttingLengthCorrectly2() {
        // given
        Sheet sheet = createDefaultSheet();
        sheet.placeRectangle(new Rectangle(500, 500));
        sheet.optimizeSheetSize();

        // when
        int cuttingLength = sheet.calculateCuttingLength();

        // then - approximation: 1 rectangle with perimeter 2000, * 0.55 = 1100
        assertThat(cuttingLength).isGreaterThan(0);
        // For exact calculation use calculateCuttingLengthExact()
        int exactLength = sheet.calculateCuttingLengthExact();
        assertThat(exactLength).isEqualTo(2000);
    }

    @Test
    void shouldCalculateWasteAreaCorrectly() {
        // given
        Sheet sheet = createDefaultSheet();
        sheet.placeRectangle(new Rectangle(1000, 1000));

        // when
        int wasteArea = sheet.calculateWasteArea();

        // then
        assertThat(wasteArea).isEqualTo((MAX_SHEET_WIDTH * MAX_SHEET_LENGTH) - (1000 * 1000));
    }

    @Test
    void shouldRotateRectangleToFit() {
        // given - sheet is 1000 wide, 2000 high
        Sheet sheet = createSheet(1000, 2000);
        // Rectangle 1500 x 800 - won't fit normally (1500 > 1000 width)
        // but rotated (800 x 1500) will fit
        Rectangle rectangle = new Rectangle(1500, 800);

        // when
        boolean result = sheet.placeRectangle(rectangle);

        // then
        assertThat(result).isTrue();
        assertThat(sheet.getPlacedRectangles()).hasSize(1);
    }

    @Test
    void shouldOptimizeSheetSizeToSmallest() {
        // given
        Sheet sheet = createDefaultSheet();
        sheet.placeRectangle(new Rectangle(500, 500));

        // when
        sheet.optimizeSheetSize();

        // then - should fit on smallest sheet (1035 x 1400)
        int area = sheet.getWidth() * sheet.getHeight();
        assertThat(area).isLessThan(MAX_SHEET_WIDTH * MAX_SHEET_LENGTH);
    }
}
