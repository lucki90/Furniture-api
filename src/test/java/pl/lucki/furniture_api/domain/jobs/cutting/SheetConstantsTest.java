package pl.lucki.furniture_api.domain.jobs.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SheetConstantsTest {

  @Nested
  class SheetDimensions {

    @Test
    void shouldHaveCorrectMaxSheetLength() {
      assertThat(SheetConstants.MAX_SHEET_LENGTH).isEqualTo(2800);
    }

    @Test
    void shouldHaveCorrectMaxSheetWidth() {
      assertThat(SheetConstants.MAX_SHEET_WIDTH).isEqualTo(2070);
    }

    @Test
    void shouldHaveCorrectHalfSheetLength() {
      assertThat(SheetConstants.HALF_SHEET_LENGTH).isEqualTo(1400);
    }

    @Test
    void shouldHaveCorrectHalfSheetWidth() {
      assertThat(SheetConstants.HALF_SHEET_WIDTH).isEqualTo(1035);
    }

    @Test
    void halfSheetLengthShouldBeHalfOfMaxLength() {
      assertThat(SheetConstants.HALF_SHEET_LENGTH).isEqualTo(SheetConstants.MAX_SHEET_LENGTH / 2);
    }

    @Test
    void halfSheetWidthShouldBeApproximatelyHalfOfMaxWidth() {
      // Half of 2070 is 1035
      assertThat(SheetConstants.HALF_SHEET_WIDTH).isEqualTo(SheetConstants.MAX_SHEET_WIDTH / 2);
    }
  }

  @Nested
  class ConversionConstants {

    @Test
    void shouldHaveCorrectMillimetersInMeter() {
      assertThat(SheetConstants.MM_IN_METER).isEqualTo(1000);
    }

    @Test
    void shouldHaveReasonableCuttingLengthFactor() {
      // Factor should be between 0 and 1
      assertThat(SheetConstants.CUTTING_LENGTH_FACTOR).isBetween(0.0, 1.0);
      // Specifically should be 0.55
      assertThat(SheetConstants.CUTTING_LENGTH_FACTOR).isEqualTo(0.55);
    }
  }

  @Nested
  class AvailableSheetSizes {

    @Test
    void shouldHaveFourAvailableSizes() {
      assertThat(SheetConstants.AVAILABLE_SHEET_SIZES).hasNumberOfRows(4);
    }

    @Test
    void eachSizeShouldHaveWidthAndHeight() {
      for (int[] size : SheetConstants.AVAILABLE_SHEET_SIZES) {
        assertThat(size).hasSize(2);
      }
    }

    @Test
    void shouldContainFullSheet() {
      // Full sheet: 2070 x 2800
      boolean hasFullSheet = false;
      for (int[] size : SheetConstants.AVAILABLE_SHEET_SIZES) {
        if (size[0] == SheetConstants.MAX_SHEET_WIDTH &&
            size[1] == SheetConstants.MAX_SHEET_LENGTH) {
          hasFullSheet = true;
          break;
        }
      }
      assertThat(hasFullSheet).isTrue();
    }

    @Test
    void shouldContainHalfSheetByWidth() {
      // Half by width: 1035 x 2800
      boolean hasHalfWidthSheet = false;
      for (int[] size : SheetConstants.AVAILABLE_SHEET_SIZES) {
        if (size[0] == SheetConstants.HALF_SHEET_WIDTH &&
            size[1] == SheetConstants.MAX_SHEET_LENGTH) {
          hasHalfWidthSheet = true;
          break;
        }
      }
      assertThat(hasHalfWidthSheet).isTrue();
    }

    @Test
    void shouldContainHalfSheetByLength() {
      // Half by length: 2070 x 1400
      boolean hasHalfLengthSheet = false;
      for (int[] size : SheetConstants.AVAILABLE_SHEET_SIZES) {
        if (size[0] == SheetConstants.MAX_SHEET_WIDTH &&
            size[1] == SheetConstants.HALF_SHEET_LENGTH) {
          hasHalfLengthSheet = true;
          break;
        }
      }
      assertThat(hasHalfLengthSheet).isTrue();
    }

    @Test
    void shouldContainQuarterSheet() {
      // Quarter sheet: 1035 x 1400
      boolean hasQuarterSheet = false;
      for (int[] size : SheetConstants.AVAILABLE_SHEET_SIZES) {
        if (size[0] == SheetConstants.HALF_SHEET_WIDTH &&
            size[1] == SheetConstants.HALF_SHEET_LENGTH) {
          hasQuarterSheet = true;
          break;
        }
      }
      assertThat(hasQuarterSheet).isTrue();
    }

    @Test
    void allSheetsShouldHavePositiveDimensions() {
      for (int[] size : SheetConstants.AVAILABLE_SHEET_SIZES) {
        assertThat(size[0]).isPositive();
        assertThat(size[1]).isPositive();
      }
    }

    @Test
    void sheetsShouldBeOrderedByAreaDescending() {
      // First should be largest, last should be smallest
      int firstArea = SheetConstants.AVAILABLE_SHEET_SIZES[0][0] * SheetConstants.AVAILABLE_SHEET_SIZES[0][1];
      int lastArea = SheetConstants.AVAILABLE_SHEET_SIZES[3][0] * SheetConstants.AVAILABLE_SHEET_SIZES[3][1];

      assertThat(firstArea).isGreaterThan(lastArea);
    }
  }
}
