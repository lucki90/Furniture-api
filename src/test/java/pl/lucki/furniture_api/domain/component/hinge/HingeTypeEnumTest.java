package pl.lucki.furniture_api.domain.component.hinge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class HingeTypeEnumTest {

  @Nested
  class EnumValues {

    @Test
    void shouldHaveExactlyTwoValues() {
      assertThat(HingeTypeEnum.values()).hasSize(2);
    }

    @Test
    void shouldContainGtvStandardQuiet() {
      assertThat(HingeTypeEnum.GTV_STANDARD_QUIET).isNotNull();
      assertThat(HingeTypeEnum.GTV_STANDARD_QUIET.name()).isEqualTo("GTV_STANDARD_QUIET");
    }

    @Test
    void shouldContainBlumStandardQuiet() {
      assertThat(HingeTypeEnum.BLUM_STANDARD_QUIET).isNotNull();
      assertThat(HingeTypeEnum.BLUM_STANDARD_QUIET.name()).isEqualTo("BLUM_STANDARD_QUIET");
    }

    @Test
    void shouldHaveCorrectOrdinalValues() {
      assertThat(HingeTypeEnum.GTV_STANDARD_QUIET.ordinal()).isZero();
      assertThat(HingeTypeEnum.BLUM_STANDARD_QUIET.ordinal()).isEqualTo(1);
    }
  }

  @Nested
  class ValueOf {

    @ParameterizedTest
    @EnumSource(HingeTypeEnum.class)
    void shouldReturnEnumForValidName(HingeTypeEnum type) {
      HingeTypeEnum result = HingeTypeEnum.valueOf(type.name());
      assertThat(result).isEqualTo(type);
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "gtv_standard_quiet", "BLUM", ""})
    void shouldThrowExceptionForInvalidName(String invalidName) {
      assertThatThrownBy(() -> HingeTypeEnum.valueOf(invalidName))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Nested
  class EnumBehavior {

    @ParameterizedTest
    @EnumSource(HingeTypeEnum.class)
    void toStringShouldReturnName(HingeTypeEnum type) {
      assertThat(type.toString()).isEqualTo(type.name());
    }

    @Test
    void gtvShouldComeBeforeBlum() {
      assertThat(HingeTypeEnum.GTV_STANDARD_QUIET.compareTo(HingeTypeEnum.BLUM_STANDARD_QUIET))
          .isLessThan(0);
    }
  }
}
