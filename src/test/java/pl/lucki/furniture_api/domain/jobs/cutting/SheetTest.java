package pl.lucki.furniture_api.domain.jobs.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class SheetTest {

  @Test
  void shouldPlaceRectangleSuccessfully() {
    // given
    Sheet sheet = new Sheet(2070, 2800, new ArrayList<>());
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
    Sheet sheet = new Sheet(2070, 2800, new ArrayList<>());
    Rectangle rectangle = new Rectangle(3000, 3000);

    boolean result = sheet.placeRectangle(rectangle);

    assertThat(result).isFalse();
  }

  @Test
  void shouldCalculateCuttingLengthCorrectly() {
    // given
    Sheet sheet = new Sheet(2070, 2800, new ArrayList<>());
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
    Sheet sheet = new Sheet(2070, 2800, new ArrayList<>());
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
    Sheet sheet = new Sheet(2070, 2800, new ArrayList<>());
    sheet.placeRectangle(new Rectangle(1000, 1000));

    // when
    int wasteArea = sheet.calculateWasteArea();

    // then
    assertThat(wasteArea).isEqualTo((2070 * 2800) - (1000 * 1000));
  }

  @Test
  void shouldRotateRectangleToFit() {
    // given - sheet is 1000 wide, 2000 high
    Sheet sheet = new Sheet(1000, 2000, new ArrayList<>());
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
    Sheet sheet = new Sheet(2070, 2800, new ArrayList<>());
    sheet.placeRectangle(new Rectangle(500, 500));

    // when
    sheet.optimizeSheetSize();

    // then - should fit on smallest sheet (1035 x 1400)
    int area = sheet.getWidth() * sheet.getHeight();
    assertThat(area).isLessThan(2070 * 2800);
  }
}
