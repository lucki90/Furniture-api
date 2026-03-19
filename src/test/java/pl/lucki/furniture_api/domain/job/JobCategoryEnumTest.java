package pl.lucki.furniture_api.domain.job;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class JobCategoryEnumTest {

    @Nested
    class EnumValues {

        @Test
        void shouldHaveExpectedNumberOfValues() {
            // when
            JobCategoryEnum[] values = JobCategoryEnum.values();

            // then
            assertThat(values).hasSize(9);
        }

        @Test
        void shouldContainBoardCutting() {
            // then
            assertThat(JobCategoryEnum.BOARD_CUTTING).isNotNull();
            assertThat(JobCategoryEnum.BOARD_CUTTING.name()).isEqualTo("BOARD_CUTTING");
        }

        @Test
        void shouldContainMilling() {
            // then
            assertThat(JobCategoryEnum.MILLING).isNotNull();
            assertThat(JobCategoryEnum.MILLING.name()).isEqualTo("MILLING");
        }

        @Test
        void shouldHaveCorrectOrdinalValues() {
            // then
            assertThat(JobCategoryEnum.BOARD_CUTTING.ordinal()).isEqualTo(0);
            assertThat(JobCategoryEnum.MILLING.ordinal()).isEqualTo(1);
        }
    }

    @Nested
    class ValueOf {

        @ParameterizedTest
        @EnumSource(JobCategoryEnum.class)
        void shouldReturnEnumForValidName(JobCategoryEnum category) {
            // when
            JobCategoryEnum result = JobCategoryEnum.valueOf(category.name());

            // then
            assertThat(result).isEqualTo(category);
        }

        @Test
        void shouldReturnBoardCuttingForValidName() {
            // when
            JobCategoryEnum result = JobCategoryEnum.valueOf("BOARD_CUTTING");

            // then
            assertThat(result).isEqualTo(JobCategoryEnum.BOARD_CUTTING);
        }

        @Test
        void shouldReturnMillingForValidName() {
            // when
            JobCategoryEnum result = JobCategoryEnum.valueOf("MILLING");

            // then
            assertThat(result).isEqualTo(JobCategoryEnum.MILLING);
        }

        @ParameterizedTest
        @ValueSource(strings = {"INVALID", "board_cutting", "milling", "", "CUTTING"})
        void shouldThrowExceptionForInvalidName(String invalidName) {
            // when/then
            assertThatThrownBy(() -> JobCategoryEnum.valueOf(invalidName))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class EnumBehavior {

        @ParameterizedTest
        @EnumSource(JobCategoryEnum.class)
        void shouldBeComparableToItself(JobCategoryEnum category) {
            // then
            assertThat(category.compareTo(category)).isZero();
        }

        @Test
        void shouldMaintainDeclarationOrder() {
            // when
            JobCategoryEnum[] values = JobCategoryEnum.values();

            // then
            assertThat(values[0]).isEqualTo(JobCategoryEnum.BOARD_CUTTING);
            assertThat(values[1]).isEqualTo(JobCategoryEnum.MILLING);
        }

        @Test
        void boardCuttingShouldComeBefMilling() {
            // then
            assertThat(JobCategoryEnum.BOARD_CUTTING.compareTo(JobCategoryEnum.MILLING))
                    .isLessThan(0);
        }

        @ParameterizedTest
        @EnumSource(JobCategoryEnum.class)
        void shouldReturnSameInstanceFromValues(JobCategoryEnum category) {
            // when
            JobCategoryEnum fromValues = Arrays.stream(JobCategoryEnum.values())
                    .filter(c -> c == category)
                    .findFirst()
                    .orElseThrow();

            // then
            assertThat(fromValues).isSameAs(category);
        }
    }

    @Nested
    class StringConversion {

        @ParameterizedTest
        @EnumSource(JobCategoryEnum.class)
        void toStringShouldReturnName(JobCategoryEnum category) {
            // then
            assertThat(category.toString()).isEqualTo(category.name());
        }

        @Test
        void nameShouldBeUpperCase() {
            // then
            for (JobCategoryEnum category : JobCategoryEnum.values()) {
                assertThat(category.name()).isEqualTo(category.name().toUpperCase());
            }
        }
    }
}
