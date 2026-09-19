package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CuttingSettingsTest {

    @Nested
    class KonstruktorKanoniczny {

        @ParameterizedTest
        @ValueSource(ints = {-1, -3, -100})
        void shouldRejectNegativeKerf(int kerfMm) {
            assertThatThrownBy(() -> new CuttingSettings(
                    WasteFilterSettings.DEFAULT, false, WasteSheetSizeMode.FULL, kerfMm,
                    OptimizationPriority.LEAST_WASTE))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Grubość rzazu nie może być ujemna");
        }

        /**
         * Zero jest dopuszczalne, bo modeluje cięcie bez ubytku materiału (np. rozkrój teoretyczny).
         */
        @Test
        void shouldAcceptZeroKerf() {
            CuttingSettings settings = new CuttingSettings(
                    WasteFilterSettings.DEFAULT, false, WasteSheetSizeMode.FULL, 0,
                    OptimizationPriority.LEAST_WASTE);

            assertThat(settings.kerfMm()).isZero();
        }

        @Test
        void shouldFallBackToDefaultPriorityWhenNull() {
            CuttingSettings settings = new CuttingSettings(
                    WasteFilterSettings.DEFAULT, false, WasteSheetSizeMode.FULL, 4, null);

            assertThat(settings.optimizationPriority()).isEqualTo(OptimizationPriority.LEAST_WASTE);
        }

        /**
         * Walidacja zakresu 1–10 mm należy do warstwy żądania użytkownika; domena przepuszcza każdą nieujemną wartość.
         */
        @Test
        void shouldNotClampKerfToRequestRange() {
            CuttingSettings settings = new CuttingSettings(
                    WasteFilterSettings.DEFAULT, false, WasteSheetSizeMode.FULL, 42,
                    OptimizationPriority.FEWEST_CUTS);

            assertThat(settings.kerfMm()).isEqualTo(42);
        }
    }

    @Nested
    class ResolveKerfMm {

        @Test
        void shouldReturnDefaultForNull() {
            assertThat(CuttingSettings.resolveKerfMm(null)).isEqualTo(CuttingSettings.DEFAULT_KERF_MM);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 5, 10})
        void shouldPassThroughProvidedValue(int kerfMm) {
            assertThat(CuttingSettings.resolveKerfMm(kerfMm)).isEqualTo(kerfMm);
        }
    }

    @Nested
    class KonstruktoryKompatybilnosciowe {

        @Test
        void twoArgConstructorShouldUseDefaults() {
            CuttingSettings settings = new CuttingSettings(WasteFilterSettings.ALL_ENABLED, true);

            assertThat(settings.wasteFilter()).isEqualTo(WasteFilterSettings.ALL_ENABLED);
            assertThat(settings.grainContinuityEnabled()).isTrue();
            assertThat(settings.sheetSizeMode()).isEqualTo(WasteSheetSizeMode.FULL);
            assertThat(settings.kerfMm()).isEqualTo(CuttingSettings.DEFAULT_KERF_MM);
            assertThat(settings.optimizationPriority()).isEqualTo(OptimizationPriority.LEAST_WASTE);
        }

        @Test
        void threeArgConstructorShouldKeepSheetSizeModeAndDefaultTheRest() {
            CuttingSettings settings = new CuttingSettings(
                    WasteFilterSettings.DEFAULT, false, WasteSheetSizeMode.HALF);

            assertThat(settings.sheetSizeMode()).isEqualTo(WasteSheetSizeMode.HALF);
            assertThat(settings.kerfMm()).isEqualTo(CuttingSettings.DEFAULT_KERF_MM);
            assertThat(settings.optimizationPriority()).isEqualTo(OptimizationPriority.LEAST_WASTE);
        }
    }

    @Nested
    class Fabryki {

        @Test
        void fourArgFactoryShouldBuildFilterAndDefaults() {
            CuttingSettings settings = CuttingSettings.of(true, false, true, true);

            assertThat(settings.wasteFilter().chipboardEnabled()).isTrue();
            assertThat(settings.wasteFilter().hdfEnabled()).isFalse();
            assertThat(settings.wasteFilter().mdfEnabled()).isTrue();
            assertThat(settings.grainContinuityEnabled()).isTrue();
            assertThat(settings.sheetSizeMode()).isEqualTo(WasteSheetSizeMode.FULL);
            assertThat(settings.kerfMm()).isEqualTo(CuttingSettings.DEFAULT_KERF_MM);
            assertThat(settings.optimizationPriority()).isEqualTo(OptimizationPriority.LEAST_WASTE);
        }

        @Test
        void fiveArgFactoryShouldKeepSheetSizeMode() {
            CuttingSettings settings =
                    CuttingSettings.of(true, true, true, false, WasteSheetSizeMode.HALF);

            assertThat(settings.sheetSizeMode()).isEqualTo(WasteSheetSizeMode.HALF);
            assertThat(settings.kerfMm()).isEqualTo(CuttingSettings.DEFAULT_KERF_MM);
            assertThat(settings.optimizationPriority()).isEqualTo(OptimizationPriority.LEAST_WASTE);
        }

        @Test
        void fullFactoryShouldCarryEveryValue() {
            CuttingSettings settings = CuttingSettings.of(
                    false, true, false, true, WasteSheetSizeMode.QUARTER, 6,
                    OptimizationPriority.SMALLER_SHEETS);

            assertThat(settings.wasteFilter()).isEqualTo(new WasteFilterSettings(false, true, false));
            assertThat(settings.grainContinuityEnabled()).isTrue();
            assertThat(settings.sheetSizeMode()).isEqualTo(WasteSheetSizeMode.QUARTER);
            assertThat(settings.kerfMm()).isEqualTo(6);
            assertThat(settings.optimizationPriority()).isEqualTo(OptimizationPriority.SMALLER_SHEETS);
        }
    }

    @Nested
    class Stale {

        @Test
        void defaultShouldUseChipboardOnlyWasteAndTypicalBlade() {
            assertThat(CuttingSettings.DEFAULT.wasteFilter()).isEqualTo(WasteFilterSettings.DEFAULT);
            assertThat(CuttingSettings.DEFAULT.grainContinuityEnabled()).isFalse();
            assertThat(CuttingSettings.DEFAULT.sheetSizeMode()).isEqualTo(WasteSheetSizeMode.FULL);
            assertThat(CuttingSettings.DEFAULT.kerfMm()).isEqualTo(3);
            assertThat(CuttingSettings.DEFAULT.optimizationPriority()).isEqualTo(OptimizationPriority.LEAST_WASTE);
        }

        @Test
        void allEnabledShouldCountWasteForEveryMaterial() {
            assertThat(CuttingSettings.ALL_ENABLED.wasteFilter()).isEqualTo(WasteFilterSettings.ALL_ENABLED);
            assertThat(CuttingSettings.ALL_ENABLED.kerfMm()).isEqualTo(3);
            assertThat(CuttingSettings.ALL_ENABLED.optimizationPriority()).isEqualTo(OptimizationPriority.LEAST_WASTE);
        }
    }
}
