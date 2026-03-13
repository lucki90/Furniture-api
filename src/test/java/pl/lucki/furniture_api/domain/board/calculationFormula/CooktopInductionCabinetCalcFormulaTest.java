package pl.lucki.furniture_api.domain.board.calculationFormula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;

/**
 * Tests for CooktopInductionCabinetCalcFormula.
 *
 * <p>Induction cooktop-specific difference: backHeightHDF = standardHDF - 100mm
 * (ventilation gap for heat dissipation from the appliance electronics).
 * All other dimensions (sides, wreaths, shelves) are inherited from Standard formula.</p>
 */
@DisplayName("CooktopInductionCabinetCalcFormula Tests")
class CooktopInductionCabinetCalcFormulaTest {

    private CooktopInductionCabinetCalcFormula formula;
    private StandardCabinetTypeCalcFormula standard;

    @BeforeEach
    void setUp() {
        formula = new CooktopInductionCabinetCalcFormula();
        standard = new StandardCabinetTypeCalcFormula();
    }

    private CabinetRequest createRequest(int height, int width, int depth) {
        return CabinetRequest.builder()
                .height(height)
                .width(width)
                .depth(depth)
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(18)
                        .frontBoardThickness(18)
                        .build())
                .build();
    }

    @Nested
    @DisplayName("backHeightHDF — HDF panel height reduced by 100mm")
    class BackHeightHdfTests {

        @Test
        @DisplayName("should return standardHDF - 100mm for 720mm cabinet")
        void backHeightHDF_720mm_shouldBeStandardMinus100() {
            CabinetRequest request = createRequest(720, 600, 560);
            int expected = standard.backHeightHDF(request) - CooktopInductionCabinetCalcFormula.VENTILATION_REDUCTION_MM;
            assertEquals(expected, formula.backHeightHDF(request));
        }

        @Test
        @DisplayName("should return standardHDF - 100mm for 600mm cabinet")
        void backHeightHDF_600mm_shouldBeStandardMinus100() {
            CabinetRequest request = createRequest(600, 600, 560);
            int expected = standard.backHeightHDF(request) - CooktopInductionCabinetCalcFormula.VENTILATION_REDUCTION_MM;
            assertEquals(expected, formula.backHeightHDF(request));
        }

        @Test
        @DisplayName("should return standardHDF - 100mm for 900mm cabinet")
        void backHeightHDF_900mm_shouldBeStandardMinus100() {
            CabinetRequest request = createRequest(900, 800, 560);
            int expected = standard.backHeightHDF(request) - CooktopInductionCabinetCalcFormula.VENTILATION_REDUCTION_MM;
            assertEquals(expected, formula.backHeightHDF(request));
        }

        @Test
        @DisplayName("should be less than Standard HDF height")
        void backHeightHDF_shouldBeLessThanStandard() {
            CabinetRequest request = createRequest(720, 600, 560);
            assertTrue(formula.backHeightHDF(request) < standard.backHeightHDF(request));
        }

        @Test
        @DisplayName("should differ from gas formula (gas returns 0)")
        void backHeightHDF_shouldDifferFromGasFormula() {
            CooktopGasCabinetCalcFormula gas = new CooktopGasCabinetCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560);
            assertNotEquals(gas.backHeightHDF(request), formula.backHeightHDF(request));
            assertEquals(0, gas.backHeightHDF(request));
            assertTrue(formula.backHeightHDF(request) > 0);
        }

        @Test
        @DisplayName("VENTILATION_REDUCTION_MM constant should be 100")
        void ventilationReductionConstant_shouldBe100() {
            assertEquals(100, CooktopInductionCabinetCalcFormula.VENTILATION_REDUCTION_MM);
        }

        @Test
        @DisplayName("should never return negative value (safety guard)")
        void backHeightHDF_shouldNeverBeNegative() {
            // Even for a very short cabinet, should return at least 0
            CabinetRequest request = createRequest(120, 600, 560); // very short
            assertTrue(formula.backHeightHDF(request) >= 0);
        }
    }

    @Nested
    @DisplayName("Inherited dimensions — same as Standard formula")
    class InheritedDimensionsTests {

        @Test
        @DisplayName("sideHeight should be inherited from Standard formula")
        void sideHeight_shouldBeInheritedFromStandard() {
            CabinetRequest request = createRequest(720, 600, 560);
            assertEquals(standard.sideHeight(request), formula.sideHeight(request));
        }

        @Test
        @DisplayName("bottomWreathWidth should be inherited from Standard formula")
        void bottomWreathWidth_shouldBeInheritedFromStandard() {
            CabinetRequest request = createRequest(720, 600, 560);
            assertEquals(standard.bottomWreathWidth(request), formula.bottomWreathWidth(request));
        }

        @Test
        @DisplayName("wreathWidth should be inherited from Standard formula")
        void wreathWidth_shouldBeInheritedFromStandard() {
            CabinetRequest request = createRequest(720, 600, 560);
            assertEquals(standard.wreathWidth(request), formula.wreathWidth(request));
        }

        @Test
        @DisplayName("backWidthHDF should be inherited from Standard formula")
        void backWidthHDF_shouldBeInheritedFromStandard() {
            CabinetRequest request = createRequest(720, 600, 560);
            assertEquals(standard.backWidthHDF(request), formula.backWidthHDF(request));
        }
    }
}
