package pl.lucki.furniture_api.kitchen.domain.plinth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("FeetType Tests")
class FeetTypeTest {

    @ParameterizedTest(name = "height={0} -> {1}")
    @CsvSource({
            "89, FEET_100",
            "95, FEET_100",
            "110, FEET_100",
            "120, FEET_120",
            "130, FEET_120",
            "135, FEET_120",
            "150, FEET_150",
            "171, FEET_150"
    })
    @DisplayName("pickForHeight should respect range, score, tie-break and clamp")
    void pickForHeight_shouldRespectHeuristic(int heightMm, FeetType expected) {
        assertThat(FeetType.pickForHeight(heightMm)).isEqualTo(expected);
    }

    @Test
    @DisplayName("110mm should prefer lower nominal when scores tie")
    void tieShouldPreferLowerNominal() {
        assertThat(FeetType.pickForHeight(110)).isEqualTo(FeetType.FEET_100);
    }

    @Test
    @DisplayName("130mm should prefer FEET_120 over FEET_150 at boundary crossover")
    void boundaryCrossoverShouldStillUseBestScore() {
        assertThat(FeetType.pickForHeight(130)).isEqualTo(FeetType.FEET_120);
    }
}
