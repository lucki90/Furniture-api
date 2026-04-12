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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("DimensionValidator")
class DimensionValidatorTest {

    @Mock
    private SheetConfigProvider sheetConfigProvider;

    private DimensionValidator validator;

    @BeforeEach
    void setUp() {
        validator = new DimensionValidator(sheetConfigProvider);
    }

    @Nested
    @DisplayName("validateCabinetDimensions")
    class ValidateCabinetDimensionsTests {

        @Test
        void shouldAcceptValidCabinetDimensions() {
            // act & assert
            assertThatNoException().isThrownBy(() -> validator.validateCabinetDimensions(600, 720, 560));
        }

        @Test
        void shouldAcceptMinimumCabinetDimensions() {
            // act & assert
            assertThatNoException().isThrownBy(() -> validator.validateCabinetDimensions(100, 100, 100));
        }

        @ParameterizedTest
        @CsvSource({
                "99,720,560,ex.dimension.too.small,Width (99 mm) is below minimum (100 mm)",
                "600,99,560,ex.dimension.too.small,Height (99 mm) is below minimum (100 mm)",
                "600,720,99,ex.dimension.too.small,Depth (99 mm) is below minimum (100 mm)",
                "600,2601,560,ex.dimension.height.exceeds.max,Height (2601 mm) exceeds maximum cabinet height (2600 mm)",
                "2401,720,560,ex.dimension.width.exceeds.max,Width (2401 mm) exceeds maximum cabinet width (2400 mm)",
                "600,720,801,ex.dimension.depth.exceeds.max,Depth (801 mm) exceeds maximum cabinet depth (800 mm)"
        })
        void shouldRejectInvalidCabinetDimensions(int width, int height, int depth, String expectedCode,
                String expectedLogMessage) {
            // act
            DimensionValidationException exception = assertThrows(
                    DimensionValidationException.class,
                    () -> validator.validateCabinetDimensions(width, height, depth)
            );

            // assert
            assertThat(exception.getCode()).isEqualTo(expectedCode);
            assertThat(exception.getLogMessage()).isEqualTo(expectedLogMessage);
        }

        @Test
        void shouldAcceptMaximumCabinetDimensions() {
            // act & assert
            assertThatNoException().isThrownBy(() -> validator.validateCabinetDimensions(2400, 2600, 800));
        }
    }

    @Nested
    @DisplayName("validateBoardDimensions")
    class ValidateBoardDimensionsTests {

        @BeforeEach
        void setUpSheet() {
            when(sheetConfigProvider.getMaxSheetLength()).thenReturn(2800);
            when(sheetConfigProvider.getMaxSheetWidth()).thenReturn(2070);
        }

        @Test
        void shouldAcceptBoardThatFitsNormally() {
            // act & assert
            assertThatNoException().isThrownBy(() -> validator.validateBoardDimensions(1000, 2000));
        }

        @Test
        void shouldAcceptBoardThatFitsRotated() {
            // act & assert
            assertThatNoException().isThrownBy(() -> validator.validateBoardDimensions(2500, 1000));
        }

        @Test
        void shouldRejectBoardThatExceedsSheetInBothOrientations() {
            // act
            DimensionValidationException exception = assertThrows(
                    DimensionValidationException.class,
                    () -> validator.validateBoardDimensions(3000, 3000)
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.dimension.exceeds.sheet");
            assertThat(exception.getLogMessage())
                    .isEqualTo("Board dimensions 3000x3000 mm exceed maximum sheet size 2070x2800 mm");
        }

        @ParameterizedTest
        @CsvSource({
                "0,1000,Width (0 mm) is below minimum (1 mm)",
                "-1,1000,Width (-1 mm) is below minimum (1 mm)",
                "1000,0,Height (0 mm) is below minimum (1 mm)",
                "1000,-1,Height (-1 mm) is below minimum (1 mm)"
        })
        void shouldRejectBoardWithNonPositiveDimension(int width, int height, String expectedLogMessage) {
            // act
            DimensionValidationException exception = assertThrows(
                    DimensionValidationException.class,
                    () -> validator.validateBoardDimensions(width, height)
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.dimension.too.small");
            assertThat(exception.getLogMessage()).isEqualTo(expectedLogMessage);
        }

        @Test
        void shouldAcceptBoardExactlyOnSheetBoundary() {
            // act & assert
            assertThatNoException().isThrownBy(() -> validator.validateBoardDimensions(2070, 2800));
        }
    }

    @Nested
    @DisplayName("validateDimension")
    class ValidateDimensionTests {

        @Test
        void shouldAcceptValueInRange() {
            // act & assert
            assertThatNoException().isThrownBy(() -> validator.validateDimension("width", 500, 100, 1000));
        }

        @Test
        void shouldAcceptValueAtMin() {
            // act & assert
            assertThatNoException().isThrownBy(() -> validator.validateDimension("depth", 100, 100, 800));
        }

        @Test
        void shouldAcceptValueAtMax() {
            // act & assert
            assertThatNoException().isThrownBy(() -> validator.validateDimension("height", 2600, 100, 2600));
        }

        @ParameterizedTest
        @CsvSource({
                "shelfHeight,49,50,500,ex.dimension.too.small,shelfHeight (49 mm) is below minimum (50 mm)",
                "ovenHeight,601,100,600,ex.dimension.too.large,ovenHeight (601 mm) exceeds maximum (600 mm)"
        })
        void shouldRejectValueOutOfRange(String dimensionName, int value, int min, int max, String expectedCode,
                String expectedLogMessage) {
            // act
            DimensionValidationException exception = assertThrows(
                    DimensionValidationException.class,
                    () -> validator.validateDimension(dimensionName, value, min, max)
            );

            // assert
            assertThat(exception.getCode()).isEqualTo(expectedCode);
            assertThat(exception.getLogMessage()).isEqualTo(expectedLogMessage);
        }
    }

    @Nested
    @DisplayName("canFitOnSheet")
    class CanFitOnSheetTests {

        @BeforeEach
        void setUpSheet() {
            when(sheetConfigProvider.getMaxSheetLength()).thenReturn(2800);
            when(sheetConfigProvider.getMaxSheetWidth()).thenReturn(2070);
        }

        @Test
        void shouldReturnTrueWhenBoardFitsNormally() {
            assertThat(validator.canFitOnSheet(1000, 2000)).isTrue();
        }

        @Test
        void shouldReturnTrueWhenBoardFitsRotated() {
            assertThat(validator.canFitOnSheet(2500, 1000)).isTrue();
        }

        @Test
        void shouldReturnFalseWhenBoardDoesNotFit() {
            assertThat(validator.canFitOnSheet(3000, 3000)).isFalse();
        }

        @ParameterizedTest
        @CsvSource({
                "0,1000",
                "-1,1000",
                "1000,0",
                "1000,-1"
        })
        void shouldReturnFalseForNonPositiveDimension(int width, int height) {
            assertThat(validator.canFitOnSheet(width, height)).isFalse();
        }
    }
}
