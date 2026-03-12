package pl.lucki.furniture_api.domain.board.calculationFormula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;

/**
 * Tests for DishwasherCabinetCalcFormula.
 *
 * <p>Key characteristic: dishwasher module has no corpus sides or wreaths —
 * only a front board is calculated. All dimension formulas are inherited from Standard.</p>
 */
class DishwasherCabinetCalcFormulaTest {

    private DishwasherCabinetCalcFormula formula;
    private StandardCabinetTypeCalcFormula standard;

    @BeforeEach
    void setUp() {
        formula = new DishwasherCabinetCalcFormula();
        standard = new StandardCabinetTypeCalcFormula();
    }

    // ==================== CORE DISHWASHER BEHAVIOUR ====================

    @Nested
    class CorpusSkipFlags {

        @Test
        void includeSides_shouldReturnFalse() {
            assertFalse(formula.includeSides());
        }

        @Test
        void includeWreaths_shouldReturnFalse() {
            assertFalse(formula.includeWreaths());
        }

        @Test
        void standardFormula_includeSides_shouldReturnTrue() {
            assertTrue(standard.includeSides());
        }

        @Test
        void standardFormula_includeWreaths_shouldReturnTrue() {
            assertTrue(standard.includeWreaths());
        }
    }

    // ==================== INHERITED FROM STANDARD (unchanged) ====================

    @Nested
    class InheritedDimensions {

        @Test
        void frontHeight_shouldMatchStandard() {
            CabinetRequest request = createRequest(720, 600, 570);
            assertEquals(standard.frontHeight(request, 2), formula.frontHeight(request, 2));
        }

        @Test
        void singleFrontWidth_shouldMatchStandard_for450mm() {
            CabinetRequest request = createRequest(720, 450, 570);
            assertEquals(standard.singleFrontWidth(request, 2), formula.singleFrontWidth(request, 2));
        }

        @Test
        void singleFrontWidth_shouldMatchStandard_for600mm() {
            CabinetRequest request = createRequest(720, 600, 570);
            assertEquals(standard.singleFrontWidth(request, 2), formula.singleFrontWidth(request, 2));
        }

        @Test
        void sideVeneerY_shouldReturn2_inheritedFromStandard() {
            assertEquals(2, formula.sideVeneerY());
        }

        @Test
        void bottomWreathVeneerX_shouldReturn0_inheritedFromStandard() {
            assertEquals(0, formula.bottomWreathVeneerX());
        }
    }

    // ==================== HELPER METHODS ====================

    private CabinetRequest createRequest(int height, int width, int depth) {
        return CabinetRequest.builder()
                .height(height)
                .width(width)
                .depth(depth)
                .needBacks(false)
                .materialRequest(createMaterialRequest())
                .build();
    }

    private MaterialRequest createMaterialRequest() {
        return MaterialRequest.builder()
                .boxMaterial("CHIPBOARD")
                .boxBoardThickness(18)
                .boxColor("WHITE")
                .frontMaterial("CHIPBOARD")
                .frontBoardThickness(18)
                .frontColor("WHITE")
                .build();
    }
}
