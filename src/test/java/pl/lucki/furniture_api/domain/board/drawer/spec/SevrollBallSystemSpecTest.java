package pl.lucki.furniture_api.domain.board.drawer.spec;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.NavigableMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;

class SevrollBallSystemSpecTest {

  @Test
  void instance_shouldBeSingleton() {
    // Act
    SevrollBallSystemSpec instance1 = SevrollBallSystemSpec.INSTANCE;
    SevrollBallSystemSpec instance2 = SevrollBallSystemSpec.INSTANCE;

    // Assert
    assertSame(instance1, instance2, "Should return the same singleton instance");
  }

  @Test
  void getDrawerModel_shouldReturnSevrollBall() {
    // Act
    DrawerModelEnum model = SevrollBallSystemSpec.INSTANCE.getDrawerModel();

    // Assert
    assertEquals(DrawerModelEnum.SEVROLL_BALL, model);
  }

  @Test
  void getMinSlideAdjustedDepth_shouldReturn250() {
    // Act
    int minDepth = SevrollBallSystemSpec.INSTANCE.getMinSlideAdjustedDepth();

    // Assert
    assertEquals(250, minDepth);
  }

  @Test
  void getSlideLengthMap_shouldNotBeNull() {
    // Act
    NavigableMap<Integer, Integer> map = SevrollBallSystemSpec.INSTANCE.getSlideLengthMap();

    // Assert
    assertAll(
        () -> assertNotNull(map, "Slide length map should not be null"),
        () -> assertFalse(map.isEmpty(), "Slide length map should not be empty")
    );
  }

  @Test
  void getSlideLengthMap_shouldBeUnmodifiable() {
    // Arrange
    NavigableMap<Integer, Integer> map = SevrollBallSystemSpec.INSTANCE.getSlideLengthMap();

    // Act & Assert
    assertThrows(UnsupportedOperationException.class, () -> map.put(999, 999),
        "Slide length map should be unmodifiable");
  }

  @ParameterizedTest
  @CsvSource({
      "300, 250",   // depth 300 -> slide 250
      "350, 300",   // depth 350 -> slide 300
      "400, 350",   // depth 400 -> slide 350
      "450, 400",   // depth 450 -> slide 400
      "500, 450",   // depth 500 -> slide 450
      "550, 500",   // depth 550 -> slide 500
      "600, 550",   // depth 600 -> slide 550
      "650, 600",   // depth 650 -> slide 600
  })
  void getSlideLengthMap_shouldContainCorrectMappings(int depthKey, int expectedSlideLength) {
    // Arrange
    NavigableMap<Integer, Integer> map = SevrollBallSystemSpec.INSTANCE.getSlideLengthMap();

    // Act
    Integer actualSlideLength = map.get(depthKey);

    // Assert
    assertEquals(expectedSlideLength, actualSlideLength,
        String.format("Depth key %d should map to slide length %d", depthKey, expectedSlideLength));
  }

  @Test
  void getSlideLengthMap_shouldHaveMaxValueEntry() {
    // Arrange
    NavigableMap<Integer, Integer> map = SevrollBallSystemSpec.INSTANCE.getSlideLengthMap();

    // Act
    Integer maxSlide = map.get(Integer.MAX_VALUE);

    // Assert
    assertEquals(650, maxSlide, "MAX_VALUE key should map to 650mm slide");
  }

  @Test
  void sevrollShouldHaveLowerMinDepthThanAntaro() {
    // Act
    int sevrollMin = SevrollBallSystemSpec.INSTANCE.getMinSlideAdjustedDepth();
    int antaroMin = AntaroSystemSpec.INSTANCE.getMinSlideAdjustedDepth();

    // Assert
    assertEquals(20, antaroMin - sevrollMin,
        "Antaro should require 20mm more depth than Sevroll");
  }

  @ParameterizedTest
  @CsvSource({
      "255, 250",   // between 250 and 300 -> ceiling gives 250
      "320, 300",   // between 300 and 350 -> ceiling gives 300
      "380, 350",   // between 350 and 400 -> ceiling gives 350
      "700, 650",   // above 650 -> ceiling gives 650 (MAX_VALUE entry)
  })
  void getSlideLengthMap_ceilingEntry_shouldReturnCorrectSlide(int adjustedDepth, int expectedSlide) {
    // Arrange
    NavigableMap<Integer, Integer> map = SevrollBallSystemSpec.INSTANCE.getSlideLengthMap();

    // Act
    var entry = map.ceilingEntry(adjustedDepth);

    // Assert
    assertNotNull(entry, "Ceiling entry should not be null");
    assertEquals(expectedSlide, entry.getValue());
  }
}
