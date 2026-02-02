package pl.lucki.furniture_api.domain.component.hanger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HangerModelEnumTest {

  @Nested
  class EnumValues {

    @Test
    void shouldHaveExactlyOneValue() {
      assertThat(HangerModelEnum.values()).hasSize(1);
    }

    @Test
    void shouldContainBlumStandard() {
      assertThat(HangerModelEnum.BLUM_STANDARD).isNotNull();
      assertThat(HangerModelEnum.BLUM_STANDARD.name()).isEqualTo("BLUM_STANDARD");
    }

    @Test
    void shouldHaveCorrectOrdinalValue() {
      assertThat(HangerModelEnum.BLUM_STANDARD.ordinal()).isZero();
    }
  }

  @Nested
  class ValueOf {

    @Test
    void shouldReturnEnumForValidName() {
      HangerModelEnum result = HangerModelEnum.valueOf("BLUM_STANDARD");
      assertThat(result).isEqualTo(HangerModelEnum.BLUM_STANDARD);
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "blum_standard", "STANDARD", ""})
    void shouldThrowExceptionForInvalidName(String invalidName) {
      assertThatThrownBy(() -> HangerModelEnum.valueOf(invalidName))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Nested
  class EnumBehavior {

    @Test
    void toStringShouldReturnName() {
      assertThat(HangerModelEnum.BLUM_STANDARD.toString()).isEqualTo("BLUM_STANDARD");
    }

    @Test
    void shouldBeComparableToItself() {
      assertThat(HangerModelEnum.BLUM_STANDARD.compareTo(HangerModelEnum.BLUM_STANDARD)).isZero();
    }
  }
}
