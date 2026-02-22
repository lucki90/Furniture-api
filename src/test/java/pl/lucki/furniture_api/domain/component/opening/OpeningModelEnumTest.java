package pl.lucki.furniture_api.domain.component.opening;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class OpeningModelEnumTest {

    @Nested
    class EnumValues {

        @Test
        void shouldHaveExactlyFourValues() {
            assertThat(OpeningModelEnum.values()).hasSize(4);
        }

        @Test
        void shouldContainAllExpectedModels() {
            assertThat(OpeningModelEnum.values()).containsExactly(
                    OpeningModelEnum.HANDLE,
                    OpeningModelEnum.CLICK,
                    OpeningModelEnum.MILLED,
                    OpeningModelEnum.NONE
            );
        }

        @Test
        void shouldHaveCorrectOrdinalValues() {
            assertThat(OpeningModelEnum.HANDLE.ordinal()).isZero();
            assertThat(OpeningModelEnum.CLICK.ordinal()).isEqualTo(1);
            assertThat(OpeningModelEnum.MILLED.ordinal()).isEqualTo(2);
            assertThat(OpeningModelEnum.NONE.ordinal()).isEqualTo(3);
        }
    }

    @Nested
    class ValueOf {

        @ParameterizedTest
        @EnumSource(OpeningModelEnum.class)
        void shouldReturnEnumForValidName(OpeningModelEnum model) {
            OpeningModelEnum result = OpeningModelEnum.valueOf(model.name());
            assertThat(result).isEqualTo(model);
        }

        @ParameterizedTest
        @ValueSource(strings = {"INVALID", "handle", "PUSH", ""})
        void shouldThrowExceptionForInvalidName(String invalidName) {
            assertThatThrownBy(() -> OpeningModelEnum.valueOf(invalidName))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class EnumBehavior {

        @ParameterizedTest
        @EnumSource(OpeningModelEnum.class)
        void toStringShouldReturnName(OpeningModelEnum model) {
            assertThat(model.toString()).isEqualTo(model.name());
        }

        @Test
        void handleShouldComeBeforeClick() {
            assertThat(OpeningModelEnum.HANDLE.compareTo(OpeningModelEnum.CLICK)).isLessThan(0);
        }

        @Test
        void noneShouldBeLast() {
            assertThat(OpeningModelEnum.NONE.ordinal()).isEqualTo(OpeningModelEnum.values().length - 1);
        }
    }

    @Nested
    class OpeningTypeSemantics {

        @Test
        void handleShouldRepresentTraditionalHandle() {
            assertThat(OpeningModelEnum.HANDLE.name()).isEqualTo("HANDLE");
        }

        @Test
        void clickShouldRepresentPushToOpenMechanism() {
            assertThat(OpeningModelEnum.CLICK.name()).isEqualTo("CLICK");
        }

        @Test
        void milledShouldRepresentIntegratedGripProfile() {
            assertThat(OpeningModelEnum.MILLED.name()).isEqualTo("MILLED");
        }

        @Test
        void noneShouldRepresentNoOpeningMechanism() {
            assertThat(OpeningModelEnum.NONE.name()).isEqualTo("NONE");
        }
    }
}
