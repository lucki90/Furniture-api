package pl.lucki.furniture_api.domain.board.calculationFormula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;

/**
 * Tests for CooktopGasCabinetCalcFormula.
 *
 * <p>Gas cooktop-specific difference: backHeightHDF = 0mm (no back panel — ventilation required).
 * All other dimensions are inherited from Standard formula.</p>
 */
@DisplayName("CooktopGasCabinetCalcFormula Tests")
class CooktopGasCabinetCalcFormulaTest {

    private CooktopGasCabinetCalcFormula formula;
    private StandardCabinetTypeCalcFormula standard;

    @BeforeEach
    void setUp() {
        formula = new CooktopGasCabinetCalcFormula();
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

    @Test
    @DisplayName("backHeightHDF should return 0mm — no back panel for gas cooktop")
    void backHeightHDF_shouldReturn0mm() {
        CabinetRequest request = createRequest(720, 600, 560);
        assertEquals(0, formula.backHeightHDF(request));
    }

    @Test
    @DisplayName("backHeightHDF should return 0mm regardless of cabinet height")
    void backHeightHDF_shouldReturn0mm_forAnyHeight() {
        assertEquals(0, formula.backHeightHDF(createRequest(600, 600, 560)));
        assertEquals(0, formula.backHeightHDF(createRequest(720, 600, 560)));
        assertEquals(0, formula.backHeightHDF(createRequest(900, 800, 560)));
    }

    @Test
    @DisplayName("backHeightHDF should differ from Standard formula (Standard returns > 0)")
    void backHeightHDF_shouldDifferFromStandard() {
        CabinetRequest request = createRequest(720, 600, 560);
        assertNotEquals(standard.backHeightHDF(request), formula.backHeightHDF(request));
        assertEquals(0, formula.backHeightHDF(request));
    }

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
}
