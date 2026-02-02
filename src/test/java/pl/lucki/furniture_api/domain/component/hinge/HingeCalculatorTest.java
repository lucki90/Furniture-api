package pl.lucki.furniture_api.domain.component.hinge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;

class HingeCalculatorTest {

  @Nested
  class HingeQuantityCalc {

    @Nested
    class TwoHingesThreshold {

      @Test
      void shouldReturnTwoHingesForSmallLightDoor() {
        // given - small door 500x400mm, 18mm CHIPBOARD -> light weight
        int sideWithHinges = 500;
        int sideLength = 400;
        int thickness = 18;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isEqualTo(2);
      }

      @Test
      void shouldReturnTwoHingesForMaxHeightWithinThreshold() {
        // given - 900mm height, small width -> within 2-hinge threshold
        int sideWithHinges = 900;
        int sideLength = 300;
        int thickness = 18;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isEqualTo(2);
      }
    }

    @Nested
    class ThreeHingesThreshold {

      @Test
      void shouldReturnThreeHingesForMediumDoor() {
        // given - 1200mm height door
        int sideWithHinges = 1200;
        int sideLength = 400;
        int thickness = 18;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isEqualTo(3);
      }

      @Test
      void shouldReturnThreeHingesForHeightJustAbove900() {
        // given - just above 2-hinge threshold
        int sideWithHinges = 950;
        int sideLength = 400;
        int thickness = 18;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isEqualTo(3);
      }
    }

    @Nested
    class FourHingesThreshold {

      @Test
      void shouldReturnFourHingesForTallDoor() {
        // given - 1800mm height door
        int sideWithHinges = 1800;
        int sideLength = 500;
        int thickness = 18;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isEqualTo(4);
      }

      @Test
      void shouldReturnFourHingesForMaxHeightWithinThreshold() {
        // given - 2000mm height door
        int sideWithHinges = 2000;
        int sideLength = 400;
        int thickness = 18;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isEqualTo(4);
      }
    }

    @Nested
    class FiveHingesThreshold {

      @Test
      void shouldReturnFiveHingesForVeryTallDoor() {
        // given - 2300mm height door
        int sideWithHinges = 2300;
        int sideLength = 400;
        int thickness = 18;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isEqualTo(5);
      }

      @Test
      void shouldReturnFiveHingesForMaxAllowedHeight() {
        // given - 2500mm height door (max in threshold table)
        int sideWithHinges = 2500;
        int sideLength = 400;
        int thickness = 18;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isEqualTo(5);
      }
    }

    @Nested
    class MaterialTypeInfluence {

      @Test
      void shouldConsiderMDFWeightForHingeCalculation() {
        // given - MDF is heavier than CHIPBOARD
        int sideWithHinges = 800;
        int sideLength = 500;
        int thickness = 18;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.MDF);

        // then
        assertThat(hinges).isPositive();
      }

      @Test
      void shouldConsiderChipboardWeightForHingeCalculation() {
        // given
        int sideWithHinges = 800;
        int sideLength = 500;
        int thickness = 18;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isPositive();
      }
    }

    @Nested
    class ThicknessInfluence {

      @Test
      void shouldHandleThinBoards() {
        // given - 16mm thickness
        int sideWithHinges = 700;
        int sideLength = 400;
        int thickness = 16;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isEqualTo(2);
      }

      @Test
      void shouldHandleThickBoards() {
        // given - 25mm thickness (heavier)
        int sideWithHinges = 700;
        int sideLength = 400;
        int thickness = 25;

        // when
        int hinges = HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD);

        // then
        assertThat(hinges).isPositive();
      }
    }

    @Nested
    class ValidationErrors {

      @Test
      void shouldThrowExceptionForTooHighDoor() {
        // given - door higher than max threshold (2500mm)
        int sideWithHinges = 3000;
        int sideLength = 400;
        int thickness = 18;

        // when/then
        assertThatThrownBy(() ->
            HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.CHIPBOARD))
            .isInstanceOf(HingeValidationException.class)
            .hasMessageContaining("too heavy or too high");
      }

      @Test
      void shouldThrowExceptionForDoorExceedingMaxHeight() {
        // given - door height exceeds maximum threshold (2500mm)
        // Even with light weight, height > 2500mm will fail
        int sideWithHinges = 2600; // exceeds max height threshold
        int sideLength = 400;
        int thickness = 18;

        // when/then
        assertThatThrownBy(() ->
            HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.MDF))
            .isInstanceOf(HingeValidationException.class)
            .hasMessageContaining("too heavy or too high");
      }

      @Test
      void shouldThrowExceptionForDoorExceedingMaxWeight() {
        int sideWithHinges = 2400;
        int sideLength = 800;
        int thickness = 18;

        // when/then
        assertThatThrownBy(() ->
            HingeCalculator.hingeQuantityCalc(sideWithHinges, sideLength, thickness, MaterialTypeEnum.GLASS))
            .isInstanceOf(HingeValidationException.class)
            .hasMessageContaining("too heavy or too high");
      }
    }

    @Nested
    class ParameterizedTests {

      @ParameterizedTest
      @CsvSource({
          "500, 400, 18, CHIPBOARD, 2",
          "900, 300, 18, CHIPBOARD, 2",
          "1200, 400, 18, CHIPBOARD, 3",
          "1500, 400, 18, CHIPBOARD, 3",
          "1800, 500, 18, CHIPBOARD, 4",
          "2000, 400, 18, CHIPBOARD, 4",
          "2300, 400, 18, CHIPBOARD, 5",
          "800, 400, 18, GLASS, 4"
      })
      void shouldCalculateCorrectHingeCount(int height, int width, int thickness,
          String material, int expectedHinges) {
        // when
        int hinges = HingeCalculator.hingeQuantityCalc(height, width, thickness,
            MaterialTypeEnum.valueOf(material));

        // then
        assertThat(hinges).isEqualTo(expectedHinges);
      }
    }
  }
}
