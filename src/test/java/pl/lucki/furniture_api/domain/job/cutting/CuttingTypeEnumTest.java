package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class CuttingTypeEnumTest {

    @Nested
    class EnumValues {

        @Test
        void shouldHaveTwoValues() {
            assertThat(CuttingTypeEnum.values()).hasSize(2);
        }

        @ParameterizedTest
        @CsvSource({
                "NORMAL_LESS_THAN_20, NORMAL_LESS_THAN_20",
                "NORMAL_MORE_THAN_20, NORMAL_MORE_THAN_20"
        })
        void shouldContainExpectedEnumValues(String name, CuttingTypeEnum expected) {
            assertThat(CuttingTypeEnum.valueOf(name)).isEqualTo(expected);
        }
    }

    @Nested
    class GetByBoardThickness {

        private static final int DEFAULT_THRESHOLD = 20;

        @ParameterizedTest
        @ValueSource(ints = {1, 5, 10, 15, 18, 19, 20})
        void shouldReturnNormalLessThan20ForThicknessUpToThreshold(int thickness) {
            assertThat(CuttingTypeEnum.getByBoardThickness(thickness, DEFAULT_THRESHOLD))
                    .isEqualTo(CuttingTypeEnum.NORMAL_LESS_THAN_20);
        }

        @ParameterizedTest
        @ValueSource(ints = {21, 22, 25, 30, 36, 50, 100})
        void shouldReturnNormalMoreThan20ForThicknessAboveThreshold(int thickness) {
            assertThat(CuttingTypeEnum.getByBoardThickness(thickness, DEFAULT_THRESHOLD))
                    .isEqualTo(CuttingTypeEnum.NORMAL_MORE_THAN_20);
        }

        @Test
        void shouldReturnCorrectTypeForExactThreshold() {
            // Threshold is 20mm - should be NORMAL_LESS_THAN_20
            assertThat(CuttingTypeEnum.getByBoardThickness(20, DEFAULT_THRESHOLD))
                    .isEqualTo(CuttingTypeEnum.NORMAL_LESS_THAN_20);

            // 21mm should be NORMAL_MORE_THAN_20
            assertThat(CuttingTypeEnum.getByBoardThickness(21, DEFAULT_THRESHOLD))
                    .isEqualTo(CuttingTypeEnum.NORMAL_MORE_THAN_20);
        }

        @ParameterizedTest
        @CsvSource({
                "16, NORMAL_LESS_THAN_20",
                "18, NORMAL_LESS_THAN_20",
                "20, NORMAL_LESS_THAN_20",
                "22, NORMAL_MORE_THAN_20",
                "25, NORMAL_MORE_THAN_20",
                "36, NORMAL_MORE_THAN_20"
        })
        void shouldMapCommonFurnitureBoardThicknesses(int thickness, String expectedType) {
            // given - common furniture board thicknesses
            CuttingTypeEnum expected = CuttingTypeEnum.valueOf(expectedType);

            // when
            CuttingTypeEnum result = CuttingTypeEnum.getByBoardThickness(thickness, DEFAULT_THRESHOLD);

            // then
            assertThat(result).isEqualTo(expected);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -5})
        void shouldHandleNonPositiveThickness(int thickness) {
            assertThat(CuttingTypeEnum.getByBoardThickness(thickness, DEFAULT_THRESHOLD))
                    .isEqualTo(CuttingTypeEnum.NORMAL_LESS_THAN_20);
        }

        @Test
        void shouldRespectCustomThreshold() {
            // given - custom threshold of 25mm
            int customThreshold = 25;

            // then - 22mm should be LESS_THAN with threshold 25
            assertThat(CuttingTypeEnum.getByBoardThickness(22, customThreshold))
                    .isEqualTo(CuttingTypeEnum.NORMAL_LESS_THAN_20);

            // and - 26mm should be MORE_THAN with threshold 25
            assertThat(CuttingTypeEnum.getByBoardThickness(26, customThreshold))
                    .isEqualTo(CuttingTypeEnum.NORMAL_MORE_THAN_20);
        }
    }
}
