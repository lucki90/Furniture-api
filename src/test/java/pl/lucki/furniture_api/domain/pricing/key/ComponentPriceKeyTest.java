package pl.lucki.furniture_api.domain.pricing.key;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

@DisplayName("ComponentPriceKey Tests")
class ComponentPriceKeyTest {

    @Nested
    @DisplayName("Construction validation")
    class ConstructionTests {

        @Test
        @DisplayName("Should create key with valid values")
        void shouldCreateWithValidValues() {
            ComponentPriceKey key = new ComponentPriceKey(ComponentCategoryEnum.HINGE, "BLUM_STANDARD_QUIET");
            assertThat(key.category()).isEqualTo(ComponentCategoryEnum.HINGE);
            assertThat(key.model()).isEqualTo("BLUM_STANDARD_QUIET");
        }

        @Test
        @DisplayName("Should throw when category is null")
        void shouldThrowWhenCategoryIsNull() {
            assertThatThrownBy(() -> new ComponentPriceKey(null, "BLUM_STANDARD_QUIET"))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("category cannot be null");
        }

        @Test
        @DisplayName("Should throw when model is null")
        void shouldThrowWhenModelIsNull() {
            assertThatThrownBy(() -> new ComponentPriceKey(ComponentCategoryEnum.HINGE, null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("model cannot be null");
        }

        @Test
        @DisplayName("Should throw when model is blank")
        void shouldThrowWhenModelIsBlank() {
            BaseValidationException exception = assertThrows(
                    BaseValidationException.class,
                    () -> new ComponentPriceKey(ComponentCategoryEnum.HINGE, "   "));

            assertEquals("ex.validation.component.price.key.model.blank", exception.getCode());
            assertEquals("model cannot be blank", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("toCategory()")
    class ToCategoryTests {

        @Test
        @DisplayName("Should return category enum name")
        void shouldReturnCategoryName() {
            ComponentPriceKey key = new ComponentPriceKey(ComponentCategoryEnum.HINGE, "BLUM_STANDARD_QUIET");
            assertThat(key.toCategory()).isEqualTo("HINGE");
        }

        @Test
        @DisplayName("Should return DRAWER category")
        void shouldReturnDrawerCategory() {
            ComponentPriceKey key = new ComponentPriceKey(ComponentCategoryEnum.DRAWER, "ANTARO|270mm");
            assertThat(key.toCategory()).isEqualTo("DRAWER");
        }
    }

    @Nested
    @DisplayName("toVariantKey()")
    class ToVariantKeyTests {

        @Test
        @DisplayName("Should return model as variant key")
        void shouldReturnModelAsVariantKey() {
            ComponentPriceKey key = new ComponentPriceKey(ComponentCategoryEnum.HINGE, "BLUM_STANDARD_QUIET");
            assertThat(key.toVariantKey()).isEqualTo("BLUM_STANDARD_QUIET");
        }
    }

    @Nested
    @DisplayName("of() factory")
    class OfFactoryTests {

        @Test
        @DisplayName("Should create key via of() factory")
        void shouldCreateViaOfFactory() {
            ComponentPriceKey key = ComponentPriceKey.of(ComponentCategoryEnum.FEET, "KITCHEN_STANDARD");
            assertThat(key.category()).isEqualTo(ComponentCategoryEnum.FEET);
            assertThat(key.model()).isEqualTo("KITCHEN_STANDARD");
        }
    }

    @Nested
    @DisplayName("fromStrings() factory")
    class FromStringsTests {

        @Test
        @DisplayName("Should create key from valid string category (case-insensitive)")
        void shouldCreateFromValidStringCategory() {
            ComponentPriceKey key = ComponentPriceKey.fromStrings("HINGE", "BLUM_STANDARD_QUIET");
            assertThat(key.category()).isEqualTo(ComponentCategoryEnum.HINGE);
        }

        @Test
        @DisplayName("Should create key from uppercase string category")
        void shouldCreateFromUppercaseStringCategory() {
            ComponentPriceKey key = ComponentPriceKey.fromStrings("DRAWER", "ANTARO|270mm");
            assertThat(key.category()).isEqualTo(ComponentCategoryEnum.DRAWER);
            assertThat(key.model()).isEqualTo("ANTARO|270mm");
        }

        @Test
        @DisplayName("Should trim and normalize category case")
        void shouldTrimAndNormalizeCategoryCase() {
            ComponentPriceKey key = ComponentPriceKey.fromStrings(" hinge ", "BLUM_STANDARD_QUIET");
            assertThat(key.category()).isEqualTo(ComponentCategoryEnum.HINGE);
        }

        @Test
        @DisplayName("Should throw when category is blank")
        void shouldThrowWhenCategoryIsBlank() {
            BaseValidationException exception = assertThrows(
                    BaseValidationException.class,
                    () -> ComponentPriceKey.fromStrings("   ", "BLUM_STANDARD_QUIET"));

            assertEquals("ex.validation.component.price.key.category.blank", exception.getCode());
            assertEquals("category cannot be blank", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should throw when category is invalid")
        void shouldThrowWhenCategoryIsInvalid() {
            BaseValidationException exception = assertThrows(
                    BaseValidationException.class,
                    () -> ComponentPriceKey.fromStrings("UNKNOWN", "BLUM_STANDARD_QUIET"));

            assertEquals("ex.validation.component.price.key.category.invalid", exception.getCode());
            assertEquals("Unknown component category for price key: UNKNOWN", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("Equality")
    class EqualityTests {

        @Test
        @DisplayName("Same values should be equal")
        void sameValuesShouldBeEqual() {
            ComponentPriceKey k1 = ComponentPriceKey.of(ComponentCategoryEnum.HINGE, "BLUM_STANDARD_QUIET");
            ComponentPriceKey k2 = ComponentPriceKey.of(ComponentCategoryEnum.HINGE, "BLUM_STANDARD_QUIET");
            assertThat(k1)
                    .isEqualTo(k2)
                    .hasSameHashCodeAs(k2);
        }

        @Test
        @DisplayName("Different model should not be equal")
        void differentModelShouldNotBeEqual() {
            ComponentPriceKey k1 = ComponentPriceKey.of(ComponentCategoryEnum.HINGE, "BLUM_STANDARD_QUIET");
            ComponentPriceKey k2 = ComponentPriceKey.of(ComponentCategoryEnum.HINGE, "BLUM_SOFT_CLOSE");
            assertThat(k1).isNotEqualTo(k2);
        }
    }
}
