package pl.lucki.furniture_api.domain.component.gasLift;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LiftTypeEnumTest {

  @Nested
  class EnumValues {

    @Test
    void shouldHaveExactlyOneValue() {
      assertThat(LiftTypeEnum.values()).hasSize(1);
    }

    @Test
    void shouldContainGTV() {
      assertThat(LiftTypeEnum.GTV).isNotNull();
      assertThat(LiftTypeEnum.GTV.name()).isEqualTo("GTV");
    }

    @Test
    void shouldHaveCorrectOrdinalValue() {
      assertThat(LiftTypeEnum.GTV.ordinal()).isZero();
    }
  }

  @Nested
  class ValueOf {

    @Test
    void shouldReturnGTVForValidName() {
      LiftTypeEnum result = LiftTypeEnum.valueOf("GTV");
      assertThat(result).isEqualTo(LiftTypeEnum.GTV);
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "gtv", "Gtv", "", "BLUM"})
    void shouldThrowExceptionForInvalidName(String invalidName) {
      assertThatThrownBy(() -> LiftTypeEnum.valueOf(invalidName))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Nested
  class EnumBehavior {

    @Test
    void toStringShouldReturnName() {
      assertThat(LiftTypeEnum.GTV.toString()).isEqualTo("GTV");
    }

    @Test
    void shouldBeComparableToItself() {
      assertThat(LiftTypeEnum.GTV.compareTo(LiftTypeEnum.GTV)).isZero();
    }
  }
}
