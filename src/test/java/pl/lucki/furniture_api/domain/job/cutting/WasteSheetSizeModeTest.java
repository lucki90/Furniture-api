package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@DisplayName("WasteSheetSizeMode Tests")
class WasteSheetSizeModeTest {

    @ParameterizedTest
    @EnumSource(WasteSheetSizeMode.class)
    @DisplayName("Should map every supported name to the same mode")
    void shouldMapSupportedNames(WasteSheetSizeMode mode) {
        assertThat(WasteSheetSizeMode.fromString(mode.name())).isEqualTo(mode);
    }

    @Test
    @DisplayName("Should keep FULL fallback for legacy null/unknown stored values (read compatibility)")
    void shouldFallBackToFullForLegacyValues() {
        assertThat(WasteSheetSizeMode.fromString(null)).isEqualTo(WasteSheetSizeMode.FULL);
        assertThat(WasteSheetSizeMode.fromString("HALFF")).isEqualTo(WasteSheetSizeMode.FULL);
        assertThat(WasteSheetSizeMode.fromString("half")).isEqualTo(WasteSheetSizeMode.FULL);
    }
}
