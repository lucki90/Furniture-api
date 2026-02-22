package pl.lucki.furniture_api.domain.component.hinge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.board.util.BoardWeightCalculator;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService.HingeThresholdDto;

@ExtendWith(MockitoExtension.class)
class HingeCalculatorTest {

    private static final String CHIPBOARD = "CHIPBOARD";
    private static final String MDF = "MDF";
    private static final String GLASS = "GLASS";

    @Mock
    private DomainConfigService domainConfigService;

    @Mock
    private BoardWeightCalculator boardWeightCalculator;

    private HingeCalculator hingeCalculator;

    /**
     * Standard hinge thresholds matching production data from 15-insert-config.sql: (900mm, 6kg, 2 hinges), (1500mm,
     * 12kg, 3 hinges), (2000mm, 17kg, 4 hinges), (2500mm, 22kg, 5 hinges)
     */
    private static final List<HingeThresholdDto> STANDARD_THRESHOLDS = List.of(
            new HingeThresholdDto(900, new BigDecimal("6.00"), 2),
            new HingeThresholdDto(1500, new BigDecimal("12.00"), 3),
            new HingeThresholdDto(2000, new BigDecimal("17.00"), 4),
            new HingeThresholdDto(2500, new BigDecimal("22.00"), 5)
    );

    @BeforeEach
    void setUp() {
        hingeCalculator = new HingeCalculator(domainConfigService, boardWeightCalculator);
        when(domainConfigService.getHingeThresholds()).thenReturn(STANDARD_THRESHOLDS);
    }

    @Nested
    class HingeQuantityCalc {

        @Nested
        class TwoHingesThreshold {

            @Test
            void shouldReturnTwoHingesForSmallLightDoor() {
                // given - small door 500x400mm, 18mm CHIPBOARD -> light weight (~2.5kg)
                when(boardWeightCalculator.calcWeight(500, 400, 18, CHIPBOARD))
                        .thenReturn(new BigDecimal("2.520"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(500, 400, 18, CHIPBOARD);

                // then
                assertThat(hinges).isEqualTo(2);
            }

            @Test
            void shouldReturnTwoHingesForMaxHeightWithinThreshold() {
                // given - 900mm height, small width -> within 2-hinge threshold (~3.4kg)
                when(boardWeightCalculator.calcWeight(900, 300, 18, CHIPBOARD))
                        .thenReturn(new BigDecimal("3.402"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(900, 300, 18, CHIPBOARD);

                // then
                assertThat(hinges).isEqualTo(2);
            }
        }

        @Nested
        class ThreeHingesThreshold {

            @Test
            void shouldReturnThreeHingesForMediumDoor() {
                // given - 1200mm height door (~6kg)
                when(boardWeightCalculator.calcWeight(1200, 400, 18, CHIPBOARD))
                        .thenReturn(new BigDecimal("6.048"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(1200, 400, 18, CHIPBOARD);

                // then
                assertThat(hinges).isEqualTo(3);
            }

            @Test
            void shouldReturnThreeHingesForHeightJustAbove900() {
                // given - just above 2-hinge threshold (~4.8kg)
                when(boardWeightCalculator.calcWeight(950, 400, 18, CHIPBOARD))
                        .thenReturn(new BigDecimal("4.788"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(950, 400, 18, CHIPBOARD);

                // then
                assertThat(hinges).isEqualTo(3);
            }
        }

        @Nested
        class FourHingesThreshold {

            @Test
            void shouldReturnFourHingesForTallDoor() {
                // given - 1800mm height door (~11.3kg)
                when(boardWeightCalculator.calcWeight(1800, 500, 18, CHIPBOARD))
                        .thenReturn(new BigDecimal("11.340"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(1800, 500, 18, CHIPBOARD);

                // then
                assertThat(hinges).isEqualTo(4);
            }

            @Test
            void shouldReturnFourHingesForMaxHeightWithinThreshold() {
                // given - 2000mm height door (~10kg)
                when(boardWeightCalculator.calcWeight(2000, 400, 18, CHIPBOARD))
                        .thenReturn(new BigDecimal("10.080"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(2000, 400, 18, CHIPBOARD);

                // then
                assertThat(hinges).isEqualTo(4);
            }
        }

        @Nested
        class FiveHingesThreshold {

            @Test
            void shouldReturnFiveHingesForVeryTallDoor() {
                // given - 2300mm height door (~11.6kg)
                when(boardWeightCalculator.calcWeight(2300, 400, 18, CHIPBOARD))
                        .thenReturn(new BigDecimal("11.592"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(2300, 400, 18, CHIPBOARD);

                // then
                assertThat(hinges).isEqualTo(5);
            }

            @Test
            void shouldReturnFiveHingesForMaxAllowedHeight() {
                // given - 2500mm height door (max in threshold table, ~12.6kg)
                when(boardWeightCalculator.calcWeight(2500, 400, 18, CHIPBOARD))
                        .thenReturn(new BigDecimal("12.600"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(2500, 400, 18, CHIPBOARD);

                // then
                assertThat(hinges).isEqualTo(5);
            }
        }

        @Nested
        class MaterialTypeInfluence {

            @Test
            void shouldConsiderMDFWeightForHingeCalculation() {
                // given - MDF is heavier than CHIPBOARD (~6.5kg)
                when(boardWeightCalculator.calcWeight(800, 500, 18, MDF))
                        .thenReturn(new BigDecimal("6.480"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(800, 500, 18, MDF);

                // then
                assertThat(hinges).isPositive();
            }

            @Test
            void shouldConsiderChipboardWeightForHingeCalculation() {
                // given (~5kg)
                when(boardWeightCalculator.calcWeight(800, 500, 18, CHIPBOARD))
                        .thenReturn(new BigDecimal("5.040"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(800, 500, 18, CHIPBOARD);

                // then
                assertThat(hinges).isPositive();
            }
        }

        @Nested
        class ThicknessInfluence {

            @Test
            void shouldHandleThinBoards() {
                // given - 16mm thickness (~3.1kg)
                when(boardWeightCalculator.calcWeight(700, 400, 16, CHIPBOARD))
                        .thenReturn(new BigDecimal("3.136"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(700, 400, 16, CHIPBOARD);

                // then
                assertThat(hinges).isEqualTo(2);
            }

            @Test
            void shouldHandleThickBoards() {
                // given - 25mm thickness (heavier, ~4.9kg)
                when(boardWeightCalculator.calcWeight(700, 400, 25, CHIPBOARD))
                        .thenReturn(new BigDecimal("4.900"));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(700, 400, 25, CHIPBOARD);

                // then
                assertThat(hinges).isPositive();
            }
        }

        @Nested
        class ValidationErrors {

            @Test
            void shouldThrowExceptionForTooHighDoor() {
                // given - door higher than max threshold (2500mm) -> ~25kg (too heavy)
                when(boardWeightCalculator.calcWeight(3000, 400, 18, CHIPBOARD))
                        .thenReturn(new BigDecimal("25.000"));

                // when/then
                assertThatThrownBy(() ->
                        hingeCalculator.hingeQuantityCalc(3000, 400, 18, CHIPBOARD))
                        .isInstanceOf(HingeValidationException.class)
                        .hasMessageContaining("too heavy or too high");
            }

            @Test
            void shouldThrowExceptionForDoorExceedingMaxHeight() {
                // given - door height exceeds maximum threshold (2500mm) -> ~23kg (too heavy)
                when(boardWeightCalculator.calcWeight(2600, 400, 18, MDF))
                        .thenReturn(new BigDecimal("23.000"));

                // when/then
                assertThatThrownBy(() ->
                        hingeCalculator.hingeQuantityCalc(2600, 400, 18, MDF))
                        .isInstanceOf(HingeValidationException.class)
                        .hasMessageContaining("too heavy or too high");
            }

            @Test
            void shouldThrowExceptionForDoorExceedingMaxWeight() {
                // given - glass is heavy -> ~90kg (way too heavy)
                when(boardWeightCalculator.calcWeight(2400, 800, 18, GLASS))
                        .thenReturn(new BigDecimal("90.000"));

                // when/then
                assertThatThrownBy(() ->
                        hingeCalculator.hingeQuantityCalc(2400, 800, 18, GLASS))
                        .isInstanceOf(HingeValidationException.class)
                        .hasMessageContaining("too heavy or too high");
            }
        }

        @Nested
        class ParameterizedTests {

            @ParameterizedTest
            @CsvSource({
                    "500, 400, 18, CHIPBOARD, 2.520, 2",
                    "900, 300, 18, CHIPBOARD, 3.402, 2",
                    "1200, 400, 18, CHIPBOARD, 6.048, 3",
                    "1500, 400, 18, CHIPBOARD, 7.560, 3",
                    "1800, 500, 18, CHIPBOARD, 11.340, 4",
                    "2000, 400, 18, CHIPBOARD, 10.080, 4",
                    "2300, 400, 18, CHIPBOARD, 11.592, 5",
                    "800, 400, 18, GLASS, 15.000, 4"
            })
            void shouldCalculateCorrectHingeCount(int height, int width, int thickness,
                    String material, String weight, int expectedHinges) {
                // given
                when(boardWeightCalculator.calcWeight(height, width, thickness, material))
                        .thenReturn(new BigDecimal(weight));

                // when
                int hinges = hingeCalculator.hingeQuantityCalc(height, width, thickness, material);

                // then
                assertThat(hinges).isEqualTo(expectedHinges);
            }
        }
    }
}
