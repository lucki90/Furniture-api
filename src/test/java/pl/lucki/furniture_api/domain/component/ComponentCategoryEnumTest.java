package pl.lucki.furniture_api.domain.component;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class ComponentCategoryEnumTest {

    @Nested
    class EnumValues {

        @Test
        void shouldHaveExpectedNumberOfValues() {
            // when
            ComponentCategoryEnum[] values = ComponentCategoryEnum.values();

            // then
            assertThat(values).hasSize(18);
        }

        @Test
        void shouldContainAllExpectedCategories() {
            // then
            assertThat(ComponentCategoryEnum.values()).containsExactly(
                    ComponentCategoryEnum.HINGE,
                    ComponentCategoryEnum.SHELF_SUPPORT,
                    ComponentCategoryEnum.DRAWER,
                    ComponentCategoryEnum.VENEER,
                    ComponentCategoryEnum.SHEET_WASTE,
                    ComponentCategoryEnum.HANGER,
                    ComponentCategoryEnum.FEET,
                    ComponentCategoryEnum.OPENING,
                    ComponentCategoryEnum.LIFT,
                    ComponentCategoryEnum.CORNER_MECHANISM,
                    ComponentCategoryEnum.CARGO_MECHANISM,
                    ComponentCategoryEnum.DRAINER_SYSTEM,
                    ComponentCategoryEnum.COUNTERTOP_JOIN_BOLT,
                    ComponentCategoryEnum.COUNTERTOP_STRIP,
                    ComponentCategoryEnum.COUNTERTOP_EDGE,
                    ComponentCategoryEnum.PLINTH_CLIP,
                    ComponentCategoryEnum.PLINTH_CONNECTOR,
                    ComponentCategoryEnum.FILLER_CONNECTOR
            );
        }

        @Test
        void shouldHaveCorrectOrdinalValues() {
            // then
            assertThat(ComponentCategoryEnum.HINGE.ordinal()).isZero();
            assertThat(ComponentCategoryEnum.SHELF_SUPPORT.ordinal()).isEqualTo(1);
            assertThat(ComponentCategoryEnum.DRAWER.ordinal()).isEqualTo(2);
            assertThat(ComponentCategoryEnum.VENEER.ordinal()).isEqualTo(3);
            assertThat(ComponentCategoryEnum.SHEET_WASTE.ordinal()).isEqualTo(4);
            assertThat(ComponentCategoryEnum.HANGER.ordinal()).isEqualTo(5);
            assertThat(ComponentCategoryEnum.FEET.ordinal()).isEqualTo(6);
            assertThat(ComponentCategoryEnum.OPENING.ordinal()).isEqualTo(7);
            assertThat(ComponentCategoryEnum.LIFT.ordinal()).isEqualTo(8);
            assertThat(ComponentCategoryEnum.CORNER_MECHANISM.ordinal()).isEqualTo(9);
            assertThat(ComponentCategoryEnum.CARGO_MECHANISM.ordinal()).isEqualTo(10);
            assertThat(ComponentCategoryEnum.DRAINER_SYSTEM.ordinal()).isEqualTo(11);
            assertThat(ComponentCategoryEnum.COUNTERTOP_JOIN_BOLT.ordinal()).isEqualTo(12);
            assertThat(ComponentCategoryEnum.COUNTERTOP_STRIP.ordinal()).isEqualTo(13);
            assertThat(ComponentCategoryEnum.COUNTERTOP_EDGE.ordinal()).isEqualTo(14);
            assertThat(ComponentCategoryEnum.PLINTH_CLIP.ordinal()).isEqualTo(15);
            assertThat(ComponentCategoryEnum.PLINTH_CONNECTOR.ordinal()).isEqualTo(16);
            assertThat(ComponentCategoryEnum.FILLER_CONNECTOR.ordinal()).isEqualTo(17);
        }
    }

    @Nested
    class ValueOf {

        @ParameterizedTest
        @EnumSource(ComponentCategoryEnum.class)
        void shouldReturnEnumForValidName(ComponentCategoryEnum category) {
            // when
            ComponentCategoryEnum result = ComponentCategoryEnum.valueOf(category.name());

            // then
            assertThat(result).isEqualTo(category);
        }

        @ParameterizedTest
        @ValueSource(strings = {"INVALID", "hinge", "shelf_support", "", "CABINET"})
        void shouldThrowExceptionForInvalidName(String invalidName) {
            // when/then
            assertThatThrownBy(() -> ComponentCategoryEnum.valueOf(invalidName))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class EnumBehavior {

        @ParameterizedTest
        @EnumSource(ComponentCategoryEnum.class)
        void shouldBeComparableToItself(ComponentCategoryEnum category) {
            // then
            assertThat(category).isEqualByComparingTo(category);
        }

        @ParameterizedTest
        @EnumSource(ComponentCategoryEnum.class)
        void shouldReturnSameInstanceFromValues(ComponentCategoryEnum category) {
            // when
            ComponentCategoryEnum fromValues = Arrays.stream(ComponentCategoryEnum.values())
                    .filter(c -> c == category)
                    .findFirst()
                    .orElseThrow();

            // then
            assertThat(fromValues).isSameAs(category);
        }

        @ParameterizedTest
        @EnumSource(ComponentCategoryEnum.class)
        void toStringShouldReturnName(ComponentCategoryEnum category) {
            // then
            assertThat(category).hasToString(category.name());
        }
    }

    @Nested
    class CategorySemantics {

        @ParameterizedTest
        @CsvSource({
                "HINGE, HINGE",
                "SHELF_SUPPORT, SHELF_SUPPORT",
                "DRAWER, DRAWER",
                "VENEER, VENEER",
                "SHEET_WASTE, SHEET_WASTE",
                "HANGER, HANGER",
                "FEET, FEET",
                "OPENING, OPENING",
                "LIFT, LIFT"
        })
        void categoryNameShouldMatchExpected(ComponentCategoryEnum category, String expectedName) {
            assertThat(category.name()).isEqualTo(expectedName);
        }
    }
}
