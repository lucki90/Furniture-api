package pl.lucki.furniture_api.domain.component.shelf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ShelfSupportModelEnumTest {

  @Nested
  class EnumValues {

    @Test
    void shouldHaveExactlyOneValue() {
      assertThat(ShelfSupportModelEnum.values()).hasSize(1);
    }

    @Test
    void shouldContainStandard() {
      assertThat(ShelfSupportModelEnum.STANDARD).isNotNull();
      assertThat(ShelfSupportModelEnum.STANDARD.name()).isEqualTo("STANDARD");
    }

    @Test
    void shouldHaveCorrectOrdinalValue() {
      assertThat(ShelfSupportModelEnum.STANDARD.ordinal()).isZero();
    }
  }

  @Nested
  class ValueOf {

    @Test
    void shouldReturnEnumForValidName() {
      ShelfSupportModelEnum result = ShelfSupportModelEnum.valueOf("STANDARD");
      assertThat(result).isEqualTo(ShelfSupportModelEnum.STANDARD);
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "standard", "PREMIUM", ""})
    void shouldThrowExceptionForInvalidName(String invalidName) {
      assertThatThrownBy(() -> ShelfSupportModelEnum.valueOf(invalidName))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Nested
  class EnumBehavior {

    @Test
    void toStringShouldReturnName() {
      assertThat(ShelfSupportModelEnum.STANDARD.toString()).isEqualTo("STANDARD");
    }

    @Test
    void shouldBeComparableToItself() {
      assertThat(ShelfSupportModelEnum.STANDARD.compareTo(ShelfSupportModelEnum.STANDARD)).isZero();
    }
  }
}
