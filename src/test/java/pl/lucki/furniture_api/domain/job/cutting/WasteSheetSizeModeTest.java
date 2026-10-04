package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class WasteSheetSizeModeTest {

    @ParameterizedTest
    @CsvSource({"FULL,FULL", "HALF,HALF", "QUARTER,QUARTER"})
    void shouldParseKnownValues(String input, WasteSheetSizeMode expected) {
        assertThat(WasteSheetSizeMode.fromString(input)).isEqualTo(expected);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "UNKNOWN", "full", "half"})
    void shouldReturnFullForInvalidOrNullInput(String input) {
        assertThat(WasteSheetSizeMode.fromString(input)).isEqualTo(WasteSheetSizeMode.FULL);
    }

    @Test
    void shouldHaveThreeValues() {
        assertThat(WasteSheetSizeMode.values()).containsExactlyInAnyOrder(
                WasteSheetSizeMode.FULL, WasteSheetSizeMode.HALF, WasteSheetSizeMode.QUARTER);
    }
}
