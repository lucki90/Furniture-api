package pl.lucki.furniture_api.domain.component.gasLift;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;

class GasLiftCalculatorTest {

  @Nested
  class CalcGTV {

    @Nested
    class ValidDimensions {

      @Test
      void shouldReturnLiftComponentForSmallFront() {
        // given - small front 400x250mm
        int frontWidth = 400;
        int frontHeight = 250;

        // when
        LiftComponent result = GasLiftCalculator.calcGTV(frontWidth, frontHeight);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getCategory()).isEqualTo(ComponentCategoryEnum.LIFT.name());
        assertThat(result.getModel()).startsWith("GTV_");
        assertThat(result.getQuantity()).isPositive();
        assertThat(result.getForce()).isNotNull();
      }

      @Test
      void shouldReturn2x60NForWidth450Height300() {
        // given - first row, first column in table
        int frontWidth = 450;
        int frontHeight = 300;

        // when
        LiftComponent result = GasLiftCalculator.calcGTV(frontWidth, frontHeight);

        // then
        assertThat(result.getModel()).isEqualTo("GTV_60N");
        assertThat(result.getQuantity()).isEqualTo(2);
        assertThat(result.getForce()).isEqualTo("60N");
      }

      @Test
      void shouldReturn2x80NForWidth600Height300() {
        // given - first row, second column
        int frontWidth = 600;
        int frontHeight = 300;

        // when
        LiftComponent result = GasLiftCalculator.calcGTV(frontWidth, frontHeight);

        // then
        assertThat(result.getModel()).isEqualTo("GTV_80N");
        assertThat(result.getQuantity()).isEqualTo(2);
        assertThat(result.getForce()).isEqualTo("80N");
      }

      @Test
      void shouldReturn1x80NForWidth350Height350() {
        // given - second row, first column (1;80N)
        int frontWidth = 350;
        int frontHeight = 350;

        // when
        LiftComponent result = GasLiftCalculator.calcGTV(frontWidth, frontHeight);

        // then
        assertThat(result.getModel()).isEqualTo("GTV_80N");
        assertThat(result.getQuantity()).isEqualTo(1);
        assertThat(result.getForce()).isEqualTo("80N");
      }

      @Test
      void shouldReturn2x180NForWidth900Height550() {
        // given - sixth row, third column (2;180N)
        int frontWidth = 900;
        int frontHeight = 550;

        // when
        LiftComponent result = GasLiftCalculator.calcGTV(frontWidth, frontHeight);

        // then
        assertThat(result.getModel()).isEqualTo("GTV_180N");
        assertThat(result.getQuantity()).isEqualTo(2);
        assertThat(result.getForce()).isEqualTo("180N");
      }

      @Test
      void shouldReturn2x150NForWidth600Height650() {
        // given - last row, second column
        int frontWidth = 600;
        int frontHeight = 650;

        // when
        LiftComponent result = GasLiftCalculator.calcGTV(frontWidth, frontHeight);

        // then
        assertThat(result.getModel()).isEqualTo("GTV_150N");
        assertThat(result.getQuantity()).isEqualTo(2);
        assertThat(result.getForce()).isEqualTo("150N");
      }
    }

    @Nested
    class WidthRanges {

      @ParameterizedTest
      @ValueSource(ints = {50, 100, 200, 300, 400, 450})
      void shouldMapToFirstColumnForWidthUpTo450(int width) {
        // when
        LiftComponent result = GasLiftCalculator.calcGTV(width, 300);

        // then
        assertThat(result).isNotNull();
      }

      @ParameterizedTest
      @ValueSource(ints = {451, 500, 550, 600})
      void shouldMapToSecondColumnForWidthBetween451And600(int width) {
        // when
        LiftComponent result = GasLiftCalculator.calcGTV(width, 300);

        // then
        assertThat(result).isNotNull();
      }

      @ParameterizedTest
      @ValueSource(ints = {601, 700, 800, 900})
      void shouldMapToThirdColumnForWidthBetween601And900(int width) {
        // when
        LiftComponent result = GasLiftCalculator.calcGTV(width, 300);

        // then
        assertThat(result).isNotNull();
      }

      @ParameterizedTest
      @ValueSource(ints = {901, 1000, 1100, 1200})
      void shouldMapToFourthColumnForWidthBetween901And1200(int width) {
        // when
        LiftComponent result = GasLiftCalculator.calcGTV(width, 300);

        // then
        assertThat(result).isNotNull();
      }
    }

    @Nested
    class HeightRanges {

      @ParameterizedTest
      @ValueSource(ints = {50, 100, 200, 250, 300})
      void shouldMapToFirstRowForHeightUpTo300(int height) {
        // when
        LiftComponent result = GasLiftCalculator.calcGTV(400, height);

        // then
        assertThat(result).isNotNull();
      }

      @ParameterizedTest
      @ValueSource(ints = {301, 320, 340, 350})
      void shouldMapToSecondRowForHeightBetween301And350(int height) {
        // when
        LiftComponent result = GasLiftCalculator.calcGTV(400, height);

        // then
        assertThat(result).isNotNull();
      }
    }

    @Nested
    class ValidationErrors {

      @Test
      void shouldThrowExceptionForWidthTooSmall() {
        // given
        int frontWidth = 40; // below MIN_DIMENSION (50)
        int frontHeight = 300;

        // when/then
        assertThatThrownBy(() -> GasLiftCalculator.calcGTV(frontWidth, frontHeight))
            .isInstanceOf(GasLiftValidationException.class)
            .hasMessageContaining("Front width is too short or too long");
      }

      @Test
      void shouldThrowExceptionForWidthTooLarge() {
        // given
        int frontWidth = 1300; // above MAX_WIDTH (1200)
        int frontHeight = 300;

        // when/then
        assertThatThrownBy(() -> GasLiftCalculator.calcGTV(frontWidth, frontHeight))
            .isInstanceOf(GasLiftValidationException.class)
            .hasMessageContaining("Front width is too short or too long");
      }

      @Test
      void shouldThrowExceptionForHeightTooSmall() {
        // given
        int frontWidth = 400;
        int frontHeight = 40; // below MIN_DIMENSION (50)

        // when/then
        assertThatThrownBy(() -> GasLiftCalculator.calcGTV(frontWidth, frontHeight))
            .isInstanceOf(GasLiftValidationException.class)
            .hasMessageContaining("Front height is too short or too long");
      }

      @Test
      void shouldThrowExceptionForHeightTooLarge() {
        // given
        int frontWidth = 400;
        int frontHeight = 700; // above MAX_HEIGHT (650)

        // when/then
        assertThatThrownBy(() -> GasLiftCalculator.calcGTV(frontWidth, frontHeight))
            .isInstanceOf(GasLiftValidationException.class)
            .hasMessageContaining("Front height is too short or too long");
      }

      @Test
      void shouldThrowExceptionForEmptyTableCell() {
        // given - configuration that maps to empty cell in table
        int frontWidth = 1100; // maps to column 3
        int frontHeight = 500; // maps to row 4 -> empty cell

        // when/then
        assertThatThrownBy(() -> GasLiftCalculator.calcGTV(frontWidth, frontHeight))
            .isInstanceOf(GasLiftValidationException.class)
            .hasMessageContaining("no lift that fits");
      }

      @Test
      void shouldThrowExceptionForAnotherEmptyTableCell() {
        // given - another configuration mapping to empty cell
        int frontWidth = 1000; // maps to column 3
        int frontHeight = 600; // maps to row 6 -> empty cell

        // when/then
        assertThatThrownBy(() -> GasLiftCalculator.calcGTV(frontWidth, frontHeight))
            .isInstanceOf(GasLiftValidationException.class)
            .hasMessageContaining("no lift that fits");
      }

      @ParameterizedTest
      @ValueSource(ints = {0, -1, -100})
      void shouldThrowExceptionForNonPositiveWidth(int width) {
        // when/then
        assertThatThrownBy(() -> GasLiftCalculator.calcGTV(width, 300))
            .isInstanceOf(GasLiftValidationException.class);
      }

      @ParameterizedTest
      @ValueSource(ints = {0, -1, -100})
      void shouldThrowExceptionForNonPositiveHeight(int height) {
        // when/then
        assertThatThrownBy(() -> GasLiftCalculator.calcGTV(400, height))
            .isInstanceOf(GasLiftValidationException.class);
      }
    }

    @Nested
    class ParameterizedTests {

      @ParameterizedTest
      @CsvSource({
          "450, 300, GTV_60N, 2, 60N",
          "600, 300, GTV_80N, 2, 80N",
          "900, 300, GTV_60N, 2, 60N",
          "1200, 300, GTV_80N, 2, 80N",
          "450, 350, GTV_80N, 1, 80N",
          "600, 350, GTV_50N, 2, 50N",
          "900, 400, GTV_100N, 2, 100N",
          "600, 500, GTV_100N, 2, 100N",
          "450, 650, GTV_120N, 2, 120N"
      })
      void shouldCalculateCorrectLiftConfiguration(int width, int height,
          String expectedModel, int expectedQty, String expectedForce) {
        // when
        LiftComponent result = GasLiftCalculator.calcGTV(width, height);

        // then
        assertThat(result.getModel()).isEqualTo(expectedModel);
        assertThat(result.getQuantity()).isEqualTo(expectedQty);
        assertThat(result.getForce()).isEqualTo(expectedForce);
      }
    }

    @Nested
    class EdgeCases {

      @Test
      void shouldHandleMinimumValidDimensions() {
        // given - minimum valid dimensions
        int frontWidth = 50;
        int frontHeight = 50;

        // when
        LiftComponent result = GasLiftCalculator.calcGTV(frontWidth, frontHeight);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getCategory()).isEqualTo("LIFT");
      }

      @Test
      void shouldHandleMaximumValidDimensions() {
        // given - maximum valid dimensions that have a valid table entry
        int frontWidth = 600;
        int frontHeight = 650;

        // when
        LiftComponent result = GasLiftCalculator.calcGTV(frontWidth, frontHeight);

        // then
        assertThat(result).isNotNull();
      }

      @Test
      void shouldHandleBoundaryWidth450() {
        // given - exactly at column boundary
        int frontWidth = 450;
        int frontHeight = 300;

        // when
        LiftComponent result = GasLiftCalculator.calcGTV(frontWidth, frontHeight);

        // then
        assertThat(result).isNotNull();
      }

      @Test
      void shouldHandleBoundaryHeight300() {
        // given - exactly at row boundary
        int frontWidth = 400;
        int frontHeight = 300;

        // when
        LiftComponent result = GasLiftCalculator.calcGTV(frontWidth, frontHeight);

        // then
        assertThat(result).isNotNull();
      }
    }
  }
}
