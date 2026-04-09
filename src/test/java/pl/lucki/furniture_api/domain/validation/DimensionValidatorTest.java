package pl.lucki.furniture_api.domain.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;

/**
 * Unit tests for DimensionValidator — walidacja wymiarów szafek i płyt.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DimensionValidator")
class DimensionValidatorTest {

    @Mock
    private SheetConfigProvider sheetConfigProvider;

    private DimensionValidator validator;

    @BeforeEach
    void setUp() {
        validator = new DimensionValidator(sheetConfigProvider);
    }

    // ── validateCabinetDimensions ────────────────────────────────────────────

    @Nested
    @DisplayName("validateCabinetDimensions()")
    class ValidateCabinetDimensionsTests {

        @Test
        @DisplayName("Prawidłowe wymiary — brak wyjątku")
        void validDimensions_noException() {
            assertThatNoException()
                    .isThrownBy(() -> validator.validateCabinetDimensions(600, 720, 560));
        }

        @Test
        @DisplayName("Minimalne dopuszczalne wymiary (100×100×100) — brak wyjątku")
        void minDimensions_noException() {
            assertThatNoException()
                    .isThrownBy(() -> validator.validateCabinetDimensions(100, 100, 100));
        }

        @ParameterizedTest
        @CsvSource({
                "99, 720, 560, ex.dimension.too.small, Width (99 mm) is below minimum (100 mm)",
                "600, 99, 560, ex.dimension.too.small, Height (99 mm) is below minimum (100 mm)",
                "600, 720, 99, ex.dimension.too.small, Depth (99 mm) is below minimum (100 mm)",
                "600, 2601, 560, ex.dimension.height.exceeds.max, Height (2601 mm) exceeds maximum cabinet height (2600 mm)",
                "2401, 720, 560, ex.dimension.width.exceeds.max, Width (2401 mm) exceeds maximum cabinet width (2400 mm)",
                "600, 720, 801, ex.dimension.depth.exceeds.max, Depth (801 mm) exceeds maximum cabinet depth (800 mm)"
        })
        @DisplayName("Nieprawidłowe wymiary szafki — wyjątek z poprawnym code i logMessage")
        void invalidCabinetDimensions_throwException(int width, int height, int depth, String expectedCode,
                String expectedLogMessage) {
            DimensionValidationException exception = assertThrows(DimensionValidationException.class,
                    () -> validator.validateCabinetDimensions(width, height, depth));

            assertThat(exception.getCode()).isEqualTo(expectedCode);
            assertThat(exception.getLogMessage()).isEqualTo(expectedLogMessage);
        }

        @Test
        @DisplayName("Maksymalne dopuszczalne wymiary szafki — brak wyjątku")
        void maxCabinetDimensions_noException() {
            assertThatNoException()
                    .isThrownBy(() -> validator.validateCabinetDimensions(2400, 2600, 800));
        }
    }

    // ── validateBoardDimensions ──────────────────────────────────────────────

    @Nested
    @DisplayName("validateBoardDimensions()")
    class ValidateBoardDimensionsTests {

        @BeforeEach
        void setUpSheet() {
            // Typowy arkusz: 2800×2070mm
            when(sheetConfigProvider.getMaxSheetLength()).thenReturn(2800);
            when(sheetConfigProvider.getMaxSheetWidth()).thenReturn(2070);
        }

        @Test
        @DisplayName("Płyta pasuje normalnie (w < maxWidth i h < maxLength) — brak wyjątku")
        void fitsNormally_noException() {
            assertThatNoException()
                    .isThrownBy(() -> validator.validateBoardDimensions(1000, 2000));
        }

        @Test
        @DisplayName("Płyta pasuje po obróceniu (w > maxWidth ale w < maxLength) — brak wyjątku")
        void fitsRotated_noException() {
            // width=2500 > maxWidth=2070, ale width=2500 < maxLength=2800 i height=1000 < maxWidth=2070
            assertThatNoException()
                    .isThrownBy(() -> validator.validateBoardDimensions(2500, 1000));
        }

        @Test
        @DisplayName("Płyta za duża w obu orientacjach — DimensionValidationException")
        void tooLargeInBothOrientations_throwsException() {
            // 3000×3000 > 2800×2070 w obu orientacjach
            DimensionValidationException exception = assertThrows(DimensionValidationException.class,
                    () -> validator.validateBoardDimensions(3000, 3000));

            assertThat(exception.getCode()).isEqualTo("ex.dimension.exceeds.sheet");
            assertThat(exception.getLogMessage())
                    .isEqualTo("Board dimensions 3000x3000 mm exceed maximum sheet size 2070x2800 mm");
        }

        @Test
        @DisplayName("Płyta dokładnie na granicy arkusza — brak wyjątku")
        void exactlyOnSheetBoundary_noException() {
            assertThatNoException()
                    .isThrownBy(() -> validator.validateBoardDimensions(2070, 2800));
        }
    }

    // ── validateDimension ────────────────────────────────────────────────────

    @Nested
    @DisplayName("validateDimension()")
    class ValidateDimensionTests {

        @Test
        @DisplayName("Wartość w zakresie [min, max] — brak wyjątku")
        void valueInRange_noException() {
            assertThatNoException()
                    .isThrownBy(() -> validator.validateDimension("width", 500, 100, 1000));
        }

        @Test
        @DisplayName("Wartość = min — brak wyjątku (granica włączona)")
        void valueAtMin_noException() {
            assertThatNoException()
                    .isThrownBy(() -> validator.validateDimension("depth", 100, 100, 800));
        }

        @Test
        @DisplayName("Wartość = max — brak wyjątku (granica włączona)")
        void valueAtMax_noException() {
            assertThatNoException()
                    .isThrownBy(() -> validator.validateDimension("height", 2600, 100, 2600));
        }

        @ParameterizedTest
        @CsvSource({
                "shelfHeight, 49, 50, 500, ex.dimension.too.small, shelfHeight (49 mm) is below minimum (50 mm)",
                "ovenHeight, 601, 100, 600, ex.dimension.too.large, ovenHeight (601 mm) exceeds maximum (600 mm)"
        })
        @DisplayName("Wartość poza zakresem — DimensionValidationException z poprawnym code i logMessage")
        void valueOutOfRange_throwsWithMessage(String dimensionName, int value, int min, int max, String expectedCode,
                String expectedLogMessage) {
            DimensionValidationException exception = assertThrows(DimensionValidationException.class,
                    () -> validator.validateDimension(dimensionName, value, min, max));

            assertThat(exception.getCode()).isEqualTo(expectedCode);
            assertThat(exception.getLogMessage()).isEqualTo(expectedLogMessage);
        }
    }

    // ── canFitOnSheet ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("canFitOnSheet()")
    class CanFitOnSheetTests {

        @BeforeEach
        void setUpSheet() {
            when(sheetConfigProvider.getMaxSheetLength()).thenReturn(2800);
            when(sheetConfigProvider.getMaxSheetWidth()).thenReturn(2070);
        }

        @Test
        @DisplayName("Pasuje normalnie — zwraca true")
        void fitsNormally_returnsTrue() {
            assertThat(validator.canFitOnSheet(1000, 2000)).isTrue();
        }

        @Test
        @DisplayName("Pasuje po obróceniu — zwraca true")
        void fitsRotated_returnsTrue() {
            assertThat(validator.canFitOnSheet(2500, 1000)).isTrue();
        }

        @Test
        @DisplayName("Nie pasuje w żadnej orientacji — zwraca false")
        void doesNotFit_returnsFalse() {
            assertThat(validator.canFitOnSheet(3000, 3000)).isFalse();
        }
    }
}
