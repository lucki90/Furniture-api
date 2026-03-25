package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class WasteFilterSettingsTest {

    @Nested
    class DefaultSettings {

        @Test
        void shouldEnableChipboardByDefault() {
            assertThat(WasteFilterSettings.DEFAULT.chipboardEnabled()).isTrue();
        }

        @Test
        void shouldDisableHdfByDefault() {
            assertThat(WasteFilterSettings.DEFAULT.hdfEnabled()).isFalse();
        }

        @Test
        void shouldDisableMdfByDefault() {
            assertThat(WasteFilterSettings.DEFAULT.mdfEnabled()).isFalse();
        }
    }

    @Nested
    class ShouldCalculateWasteFor {

        @ParameterizedTest
        @ValueSource(strings = {"CHIPBOARD", "chipboard", "Chipboard", "ANYTHING_ELSE"})
        void shouldReturnTrueForChipboardWhenEnabled(String material) {
            WasteFilterSettings settings = new WasteFilterSettings(true, false, false);
            assertThat(settings.shouldCalculateWasteFor(material)).isTrue();
        }

        @ParameterizedTest
        @ValueSource(strings = {"CHIPBOARD", "chipboard"})
        void shouldReturnFalseForChipboardWhenDisabled(String material) {
            WasteFilterSettings settings = new WasteFilterSettings(false, false, false);
            assertThat(settings.shouldCalculateWasteFor(material)).isFalse();
        }

        @ParameterizedTest
        @ValueSource(strings = {"HDF", "hdf"})
        void shouldReturnTrueForHdfWhenEnabled(String material) {
            WasteFilterSettings settings = new WasteFilterSettings(true, true, false);
            assertThat(settings.shouldCalculateWasteFor(material)).isTrue();
        }

        @ParameterizedTest
        @ValueSource(strings = {"HDF", "hdf"})
        void shouldReturnFalseForHdfWhenDisabled(String material) {
            WasteFilterSettings settings = new WasteFilterSettings(true, false, false);
            assertThat(settings.shouldCalculateWasteFor(material)).isFalse();
        }

        @ParameterizedTest
        @ValueSource(strings = {"MDF_LAMINATED", "MDF", "mdf", "mdf_laminated"})
        void shouldReturnTrueForMdfWhenEnabled(String material) {
            WasteFilterSettings settings = new WasteFilterSettings(true, false, true);
            assertThat(settings.shouldCalculateWasteFor(material)).isTrue();
        }

        @ParameterizedTest
        @ValueSource(strings = {"MDF_LAMINATED", "MDF"})
        void shouldReturnFalseForMdfWhenDisabled(String material) {
            WasteFilterSettings settings = new WasteFilterSettings(true, false, false);
            assertThat(settings.shouldCalculateWasteFor(material)).isFalse();
        }

        @Test
        void shouldUseFallbackChipboardRuleForNullMaterial() {
            WasteFilterSettings enabledChipboard = new WasteFilterSettings(true, false, false);
            WasteFilterSettings disabledChipboard = new WasteFilterSettings(false, false, false);

            assertThat(enabledChipboard.shouldCalculateWasteFor(null)).isTrue();
            assertThat(disabledChipboard.shouldCalculateWasteFor(null)).isFalse();
        }
    }

    @Nested
    class AllEnabled {

        @Test
        void shouldEnableAllMaterials() {
            assertThat(WasteFilterSettings.ALL_ENABLED.chipboardEnabled()).isTrue();
            assertThat(WasteFilterSettings.ALL_ENABLED.hdfEnabled()).isTrue();
            assertThat(WasteFilterSettings.ALL_ENABLED.mdfEnabled()).isTrue();
        }
    }
}
