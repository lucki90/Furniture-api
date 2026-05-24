package pl.lucki.furniture_api.domain.board.drawer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("AntaroHeightTypeEnum")
class AntaroHeightTypeEnumTest {

    @Nested
    @DisplayName("forAdjustedFrontHeight: mapowanie adjustedFront → typ wysokości")
    class ForAdjustedFrontHeight {

        @ParameterizedTest(name = "adjustedFront={0}mm → {1} (back {2}mm)")
        @CsvSource({
                // N — adjusted ≤ 84
                "69,  N, 69",
                "80,  N, 69",
                "84,  N, 69",
                // M — adjusted ≤ 116
                "85,  M, 84",
                "100, M, 84",
                "116, M, 84",
                // K — adjusted ≤ 135
                "117, K, 116",
                "130, K, 116",
                "135, K, 116",
                // C — adjusted ≤ 167
                "136, C, 167",
                "150, C, 167",
                "167, C, 167",
                // D — adjusted > 167
                "168, D, 199",
                "200, D, 199",
                "500, D, 199"
        })
        void shouldMapAdjustedFrontToCorrectType(int adjustedFront, AntaroHeightTypeEnum expectedType,
                int expectedBackHeight) {
            AntaroHeightTypeEnum result = AntaroHeightTypeEnum.forAdjustedFrontHeight(adjustedFront);

            assertThat(result).isEqualTo(expectedType);
            assertThat(result.getBackHeightMm()).isEqualTo(expectedBackHeight);
        }
    }

    @Nested
    @DisplayName("Boundary cases")
    class BoundaryTests {

        @Test
        @DisplayName("max int adjustedFront fallbacks to D")
        void maxIntFallbacksToD() {
            assertThat(AntaroHeightTypeEnum.forAdjustedFrontHeight(Integer.MAX_VALUE))
                    .isEqualTo(AntaroHeightTypeEnum.D);
        }

        @Test
        @DisplayName("each enum exposes correct backHeight constant")
        void backHeightsAreCanonical() {
            assertThat(AntaroHeightTypeEnum.N.getBackHeightMm()).isEqualTo(69);
            assertThat(AntaroHeightTypeEnum.M.getBackHeightMm()).isEqualTo(84);
            assertThat(AntaroHeightTypeEnum.K.getBackHeightMm()).isEqualTo(116);
            assertThat(AntaroHeightTypeEnum.C.getBackHeightMm()).isEqualTo(167);
            assertThat(AntaroHeightTypeEnum.D.getBackHeightMm()).isEqualTo(199);
        }
    }
}
