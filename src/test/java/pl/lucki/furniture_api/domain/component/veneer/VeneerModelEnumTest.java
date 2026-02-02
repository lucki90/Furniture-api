package pl.lucki.furniture_api.domain.component.veneer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class VeneerModelEnumTest {

  @Nested
  class EnumValues {

    @Test
    void shouldHaveExactlySixValues() {
      assertThat(VeneerModelEnum.values()).hasSize(6);
    }

    @Test
    void shouldContainAllExpectedModels() {
      assertThat(VeneerModelEnum.values()).containsExactly(
          VeneerModelEnum.BLACK_18,
          VeneerModelEnum.RED_18,
          VeneerModelEnum.WHITE_18,
          VeneerModelEnum.WHITE_16,
          VeneerModelEnum.BLACK_16,
          VeneerModelEnum.RED_16
      );
    }

    @Test
    void shouldHave18mmVariants() {
      assertThat(VeneerModelEnum.BLACK_18.name()).contains("18");
      assertThat(VeneerModelEnum.RED_18.name()).contains("18");
      assertThat(VeneerModelEnum.WHITE_18.name()).contains("18");
    }

    @Test
    void shouldHave16mmVariants() {
      assertThat(VeneerModelEnum.WHITE_16.name()).contains("16");
      assertThat(VeneerModelEnum.BLACK_16.name()).contains("16");
      assertThat(VeneerModelEnum.RED_16.name()).contains("16");
    }
  }

  @Nested
  class GetVeneerModelEnum {

    @ParameterizedTest
    @EnumSource(VeneerModelEnum.class)
    void shouldReturnEnumForExactName(VeneerModelEnum model) {
      // when
      VeneerModelEnum result = VeneerModelEnum.getVeneerModelEnum(model.name());

      // then
      assertThat(result).isEqualTo(model);
    }

    @Test
    void shouldReturnEnumForLowerCaseName() {
      // when
      VeneerModelEnum result = VeneerModelEnum.getVeneerModelEnum("black_18");

      // then
      assertThat(result).isEqualTo(VeneerModelEnum.BLACK_18);
    }

    @Test
    void shouldReturnEnumForMixedCaseName() {
      // when
      VeneerModelEnum result = VeneerModelEnum.getVeneerModelEnum("White_16");

      // then
      assertThat(result).isEqualTo(VeneerModelEnum.WHITE_16);
    }

    @Test
    void shouldReturnEnumForUpperCaseName() {
      // when
      VeneerModelEnum result = VeneerModelEnum.getVeneerModelEnum("RED_18");

      // then
      assertThat(result).isEqualTo(VeneerModelEnum.RED_18);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldThrowExceptionForNullOrEmptyName(String name) {
      // when/then
      assertThatThrownBy(() -> VeneerModelEnum.getVeneerModelEnum(name))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("cannot be null or blank");
    }

    @Test
    void shouldThrowExceptionForBlankName() {
      // when/then
      assertThatThrownBy(() -> VeneerModelEnum.getVeneerModelEnum("   "))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("cannot be null or blank");
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "GREEN_18", "BLACK_20", "UNKNOWN"})
    void shouldThrowExceptionForUnknownName(String name) {
      // when/then
      assertThatThrownBy(() -> VeneerModelEnum.getVeneerModelEnum(name))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Unknown veneer model")
          .hasMessageContaining("Available models");
    }

    @Test
    void shouldIncludeAvailableModelsInErrorMessage() {
      // when/then
      assertThatThrownBy(() -> VeneerModelEnum.getVeneerModelEnum("INVALID"))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("BLACK_18")
          .hasMessageContaining("WHITE_18");
    }
  }

  @Nested
  class FindByName {

    @ParameterizedTest
    @EnumSource(VeneerModelEnum.class)
    void shouldReturnOptionalWithEnumForExactName(VeneerModelEnum model) {
      // when
      Optional<VeneerModelEnum> result = VeneerModelEnum.findByName(model.name());

      // then
      assertThat(result).isPresent().contains(model);
    }

    @Test
    void shouldReturnOptionalWithEnumForLowerCaseName() {
      // when
      Optional<VeneerModelEnum> result = VeneerModelEnum.findByName("white_18");

      // then
      assertThat(result).isPresent().contains(VeneerModelEnum.WHITE_18);
    }

    @Test
    void shouldReturnOptionalWithEnumForMixedCaseName() {
      // when
      Optional<VeneerModelEnum> result = VeneerModelEnum.findByName("Black_16");

      // then
      assertThat(result).isPresent().contains(VeneerModelEnum.BLACK_16);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldReturnEmptyOptionalForNullOrEmptyName(String name) {
      // when
      Optional<VeneerModelEnum> result = VeneerModelEnum.findByName(name);

      // then
      assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnEmptyOptionalForBlankName() {
      // when
      Optional<VeneerModelEnum> result = VeneerModelEnum.findByName("   ");

      // then
      assertThat(result).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "GREEN_18", "BLACK_20", "UNKNOWN"})
    void shouldReturnEmptyOptionalForUnknownName(String name) {
      // when
      Optional<VeneerModelEnum> result = VeneerModelEnum.findByName(name);

      // then
      assertThat(result).isEmpty();
    }
  }

  @Nested
  class EnumBehavior {

    @ParameterizedTest
    @EnumSource(VeneerModelEnum.class)
    void toStringShouldReturnName(VeneerModelEnum model) {
      assertThat(model.toString()).isEqualTo(model.name());
    }

    @Test
    void shouldHaveCorrectOrdinalValues() {
      assertThat(VeneerModelEnum.BLACK_18.ordinal()).isZero();
      assertThat(VeneerModelEnum.RED_18.ordinal()).isEqualTo(1);
      assertThat(VeneerModelEnum.WHITE_18.ordinal()).isEqualTo(2);
      assertThat(VeneerModelEnum.WHITE_16.ordinal()).isEqualTo(3);
      assertThat(VeneerModelEnum.BLACK_16.ordinal()).isEqualTo(4);
      assertThat(VeneerModelEnum.RED_16.ordinal()).isEqualTo(5);
    }
  }

  @Nested
  class VeneerModelSemantics {

    @Test
    void modelNameShouldContainColorAndThickness() {
      for (VeneerModelEnum model : VeneerModelEnum.values()) {
        String name = model.name();
        // Each model should have format: COLOR_THICKNESS
        assertThat(name).contains("_");
        String[] parts = name.split("_");
        assertThat(parts).hasSize(2);
        // Second part should be thickness (16 or 18)
        assertThat(parts[1]).matches("\\d+");
      }
    }

    @Test
    void shouldHaveBlackColorVariants() {
      assertThat(VeneerModelEnum.BLACK_18.name()).startsWith("BLACK");
      assertThat(VeneerModelEnum.BLACK_16.name()).startsWith("BLACK");
    }

    @Test
    void shouldHaveRedColorVariants() {
      assertThat(VeneerModelEnum.RED_18.name()).startsWith("RED");
      assertThat(VeneerModelEnum.RED_16.name()).startsWith("RED");
    }

    @Test
    void shouldHaveWhiteColorVariants() {
      assertThat(VeneerModelEnum.WHITE_18.name()).startsWith("WHITE");
      assertThat(VeneerModelEnum.WHITE_16.name()).startsWith("WHITE");
    }
  }
}
