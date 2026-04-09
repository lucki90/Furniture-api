package pl.lucki.furniture_api.domain.board.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.material.MaterialService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("BoardWeightCalculator Tests")
class BoardWeightCalculatorTest {

    @Mock
    private MaterialService materialService;

    @InjectMocks
    private BoardWeightCalculator calculator;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        when(materialService.getBoardVariantDensity(anyString()))
                .thenReturn(BigDecimal.valueOf(0.7));
    }

    @Nested
    @DisplayName("Weight calculation")
    class WeightCalculationTests {

        @Test
        @DisplayName("Should calculate weight correctly for standard board")
        void shouldCalculateWeightForStandardBoard() {
            // 600mm x 400mm x 18mm chipboard, density=0.7
            // volume = 6dm * 4dm * 0.18dm = 4.32dm³
            // weight = 4.32 * 0.7 = 3.024 kg
            BigDecimal weight = calculator.calcWeight(600, 400, 18, "CHIPBOARD");

            assertThat(weight).isEqualByComparingTo(new BigDecimal("3.024"));
        }

        @Test
        @DisplayName("Should calculate weight for HDF board with different density")
        void shouldCalculateWeightForHdfBoard() {
            when(materialService.getBoardVariantDensity("HDF")).thenReturn(BigDecimal.valueOf(0.85));
            // 200mm x 100mm x 3mm, density=0.85
            // volume = 2dm * 1dm * 0.03dm = 0.06dm³
            // weight = 0.06 * 0.85 = 0.051 kg
            BigDecimal weight = calculator.calcWeight(200, 100, 3, "HDF");

            assertThat(weight).isEqualByComparingTo(new BigDecimal("0.051"));
        }

        @Test
        @DisplayName("Should round weight to 3 decimal places using HALF_UP")
        void shouldRoundToThreeDecimalPlaces() {
            when(materialService.getBoardVariantDensity(anyString()))
                    .thenReturn(BigDecimal.valueOf(0.7));
            // 100mm x 100mm x 16mm, density=0.7
            // volume = 1 * 1 * 0.16 = 0.16dm³
            // weight = 0.16 * 0.7 = 0.112 kg
            BigDecimal weight = calculator.calcWeight(100, 100, 16, "CHIPBOARD");

            assertThat(weight.scale()).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("Validation errors")
    class ValidationTests {

        @Test
        @DisplayName("Should throw NullPointerException when materialCode is null")
        void shouldThrowWhenMaterialCodeIsNull() {
            assertThatThrownBy(() -> calculator.calcWeight(600, 400, 18, null))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Should throw BoardServiceException when height is zero")
        void shouldThrowWhenHeightIsZero() {
            assertThatThrownBy(() -> calculator.calcWeight(0, 400, 18, "CHIPBOARD"))
                    .isInstanceOf(BoardServiceException.class)
                    .extracting("code")
                    .isEqualTo("ex.validation.board.dimensions.positive");
        }

        @Test
        @DisplayName("Should throw BoardServiceException when width is negative")
        void shouldThrowWhenWidthIsNegative() {
            assertThatThrownBy(() -> calculator.calcWeight(600, -1, 18, "CHIPBOARD"))
                    .isInstanceOf(BoardServiceException.class)
                    .extracting("code")
                    .isEqualTo("ex.validation.board.dimensions.positive");
        }

        @Test
        @DisplayName("Should throw BoardServiceException when thickness is zero")
        void shouldThrowWhenThicknessIsZero() {
            assertThatThrownBy(() -> calculator.calcWeight(600, 400, 0, "CHIPBOARD"))
                    .isInstanceOf(BoardServiceException.class)
                    .extracting("code")
                    .isEqualTo("ex.validation.board.dimensions.positive");
        }

        @Test
        @DisplayName("Should throw NullPointerException when density is null")
        void shouldThrowWhenDensityIsNull() {
            when(materialService.getBoardVariantDensity(anyString())).thenReturn(null);

            assertThatThrownBy(() -> calculator.calcWeight(600, 400, 18, "UNKNOWN"))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("density|null");
        }
    }
}
