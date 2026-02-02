package pl.lucki.furniture_api.domain.component.feet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FeetModelEnumTest {

  @Nested
  class EnumValues {

    @Test
    void shouldHaveExactlyOneValue() {
      assertThat(FeetModelEnum.values()).hasSize(1);
    }

    @Test
    void shouldContainKitchenStandard() {
      assertThat(FeetModelEnum.KITCHEN_STANDARD).isNotNull();
      assertThat(FeetModelEnum.KITCHEN_STANDARD.name()).isEqualTo("KITCHEN_STANDARD");
    }

    @Test
    void shouldHaveCorrectOrdinalValue() {
      assertThat(FeetModelEnum.KITCHEN_STANDARD.ordinal()).isZero();
    }
  }

  @Nested
  class ValueOf {

    @Test
    void shouldReturnEnumForValidName() {
      FeetModelEnum result = FeetModelEnum.valueOf("KITCHEN_STANDARD");
      assertThat(result).isEqualTo(FeetModelEnum.KITCHEN_STANDARD);
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "kitchen_standard", "STANDARD", ""})
    void shouldThrowExceptionForInvalidName(String invalidName) {
      assertThatThrownBy(() -> FeetModelEnum.valueOf(invalidName))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Nested
  class EnumBehavior {

    @Test
    void toStringShouldReturnName() {
      assertThat(FeetModelEnum.KITCHEN_STANDARD.toString()).isEqualTo("KITCHEN_STANDARD");
    }

    @Test
    void shouldBeComparableToItself() {
      assertThat(FeetModelEnum.KITCHEN_STANDARD.compareTo(FeetModelEnum.KITCHEN_STANDARD)).isZero();
    }
  }
}
