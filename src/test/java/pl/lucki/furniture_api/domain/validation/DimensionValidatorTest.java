package pl.lucki.furniture_api.domain.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

        @Test
        @DisplayName("Szerokość < 100mm — DimensionValidationException")
        void widthTooSmall_throwsException() {
            assertThatThrownBy(() -> validator.validateCabinetDimensions(99, 720, 560))
                    .isInstanceOf(DimensionValidationException.class)
                    .hasMessageContaining("100");
        }

        @Test
        @DisplayName("Wysokość < 100mm — DimensionValidationException")
        void heightTooSmall_throwsException() {
            assertThatThrownBy(() -> validator.validateCabinetDimensions(600, 99, 560))
                    .isInstanceOf(DimensionValidationException.class)
                    .hasMessageContaining("100");
        }

        @Test
        @DisplayName("Głębokość < 100mm — DimensionValidationException")
        void depthTooSmall_throwsException() {
            assertThatThrownBy(() -> validator.validateCabinetDimensions(600, 720, 99))
                    .isInstanceOf(DimensionValidationException.class)
                    .hasMessageContaining("100");
        }

        @Test
        @DisplayName("Wysokość > 2600mm — DimensionValidationException")
        void heightTooLarge_throwsException() {
            assertThatThrownBy(() -> validator.validateCabinetDimensions(600, 2601, 560))
                    .isInstanceOf(DimensionValidationException.class)
                    .hasMessageContaining("2600");
        }

        @Test
        @DisplayName("Szerokość > 2400mm — DimensionValidationException")
        void widthTooLarge_throwsException() {
            assertThatThrownBy(() -> validator.validateCabinetDimensions(2401, 720, 560))
                    .isInstanceOf(DimensionValidationException.class)
                    .hasMessageContaining("2400");
        }

        @Test
        @DisplayName("Głębokość > 800mm — DimensionValidationException")
        void depthTooLarge_throwsException() {
            assertThatThrownBy(() -> validator.validateCabinetDimensions(600, 720, 801))
                    .isInstanceOf(DimensionValidationException.class)
                    .hasMessageContaining("800");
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
            assertThatThrownBy(() -> validator.validateBoardDimensions(3000, 3000))
                    .isInstanceOf(DimensionValidationException.class);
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

        @Test
        @DisplayName("Wartość poniżej minimum — DimensionValidationException z komunikatem")
        void valueBelowMin_throwsWithMessage() {
            assertThatThrownBy(() -> validator.validateDimension("shelfHeight", 49, 50, 500))
                    .isInstanceOf(DimensionValidationException.class)
                    .hasMessageContaining("shelfHeight")
                    .hasMessageContaining("49");
        }

        @Test
        @DisplayName("Wartość powyżej maksimum — DimensionValidationException z komunikatem")
        void valueAboveMax_throwsWithMessage() {
            assertThatThrownBy(() -> validator.validateDimension("ovenHeight", 601, 100, 600))
                    .isInstanceOf(DimensionValidationException.class)
                    .hasMessageContaining("ovenHeight")
                    .hasMessageContaining("601");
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
