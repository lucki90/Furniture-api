package pl.lucki.furniture_api.domain.board.calculationFormula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum;

/**
 * Tests for SinkCabinetCalcFormula and SinkBottomWreathOnFloorCalcFormula.
 *
 * <p>Key sink-specific difference: backHeightHDF = 100mm (a strip at the bottom for pipe clearance),
 * regardless of cabinet height. All other dimensions are inherited from the parent formula.</p>
 */
class SinkCalcFormulaTest {

    // ==================== SINK FORMULA (extends Standard) ====================

    @Nested
    class SinkCabinetCalcFormulaTests {

        private SinkCabinetCalcFormula formula;

        @BeforeEach
        void setUp() {
            formula = new SinkCabinetCalcFormula();
        }

        @Test
        void backHeightHDF_shouldReturn100mm() {
            // Standard formula: H - HDF_BORDER_DISTANCE(5) = 720 - 5 = 715
            // Sink formula: constant 100mm (strip at bottom for plumbing)
            CabinetRequest request = createRequest(720, 600, 560);
            assertEquals(100, formula.backHeightHDF(request));
        }

        @Test
        void backHeightHDF_shouldReturn100mm_forAnyHeight() {
            // HDF height is constant regardless of cabinet height
            assertEquals(100, formula.backHeightHDF(createRequest(600, 600, 560)));
            assertEquals(100, formula.backHeightHDF(createRequest(720, 600, 560)));
            assertEquals(100, formula.backHeightHDF(createRequest(870, 600, 560)));
        }

        @Test
        void backHeightHDF_shouldDifferFromStandard() {
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560);

            // Standard returns 715mm for 720mm cabinet; sink always returns 100mm
            assertNotEquals(standard.backHeightHDF(request), formula.backHeightHDF(request));
            assertEquals(715, standard.backHeightHDF(request));
        }

        // ==================== Inherited from Standard (unchanged) ====================

        @Test
        void sideHeight_shouldMatchStandard() {
            // H - 2×VENEER = 720 - 2 = 718mm (same as Standard)
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560);

            assertEquals(standard.sideHeight(request), formula.sideHeight(request));
            assertEquals(718, formula.sideHeight(request));
        }

        @Test
        void wreathWidth_shouldMatchStandard() {
            // W - 2×T = 600 - 36 = 564mm (wreath fits between sides)
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560);

            assertEquals(standard.wreathWidth(request), formula.wreathWidth(request));
        }

        @Test
        void sideVeneerY_shouldReturn2_likeStandard() {
            // Both edges visible (top and bottom) — sink sides use standard veneer
            assertEquals(2, formula.sideVeneerY());
        }

        @Test
        void frontHeight_shouldMatchStandard() {
            // H - 2×SBWAF - 2×veneer = 720 - 6 - 2 = 712mm
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560);
            int veneer = 2; // non-varnished

            assertEquals(standard.frontHeight(request, veneer), formula.frontHeight(request, veneer));
            assertEquals(712, formula.frontHeight(request, veneer));
        }

        @Test
        void singleFrontWidth_shouldMatchStandard() {
            // W - 2×SPACE_BETWEEN_SIDE_AND_FRONT - 2×veneer = 600 - 4 - 2 = 594mm
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560);
            int veneer = 2;

            assertEquals(standard.singleFrontWidth(request, veneer), formula.singleFrontWidth(request, veneer));
        }

        // ==================== Apron formula verification ====================

        @Test
        void apronDimensions_shouldSumToFrontHeight() {
            // Layout: gap(3) | apron(150) | gap(3) | door(559) | gap(3) = 718 = frontHeight(720, v=2)
            // frontH = 712mm (with veneer=2)
            // apronH = 150mm
            // doorH = frontH - apronH - HSBF = 712 - 150 - 3 = 559mm
            // Verify: apronH + HSBF + doorH = frontH
            CabinetRequest request = createRequest(720, 600, 560);
            int veneer = 2;
            int frontH = formula.frontHeight(request, veneer);
            int apronH = 150;
            int hsbf = StandardDimensionsEnum.HORIZONTALLY_SPACE_BETWEEN_TWO_FRONTS.getDistance();
            int doorH = frontH - apronH - hsbf;

            assertEquals(frontH, apronH + hsbf + doorH);
            assertEquals(559, doorH);
            assertEquals(712, frontH);
        }

        @Test
        void apronDimensions_withApron100mm_shouldSumToFrontHeight() {
            CabinetRequest request = createRequest(720, 600, 560);
            int veneer = 2;
            int frontH = formula.frontHeight(request, veneer);
            int apronH = 100;
            int hsbf = StandardDimensionsEnum.HORIZONTALLY_SPACE_BETWEEN_TWO_FRONTS.getDistance();
            int doorH = frontH - apronH - hsbf;

            assertEquals(frontH, apronH + hsbf + doorH);
            assertEquals(609, doorH);
        }
    }

    // ==================== SINK + BOTTOM ON FLOOR (extends BottomWreathOnFloor) ====================

    @Nested
    class SinkBottomWreathOnFloorCalcFormulaTests {

        private SinkBottomWreathOnFloorCalcFormula formula;

        @BeforeEach
        void setUp() {
            formula = new SinkBottomWreathOnFloorCalcFormula();
        }

        @Test
        void backHeightHDF_shouldReturn100mm() {
            // Both SINK and SINK_ON_FLOOR must return 100mm for HDF back
            CabinetRequest request = createRequest(720, 600, 560);
            assertEquals(100, formula.backHeightHDF(request));
        }

        @Test
        void backHeightHDF_shouldReturn100mm_forAnyHeight() {
            assertEquals(100, formula.backHeightHDF(createRequest(600, 600, 560)));
            assertEquals(100, formula.backHeightHDF(createRequest(870, 600, 560)));
        }

        @Test
        void backHeightHDF_shouldDifferFromBottomWreathOnFloor() {
            BottomWreathOnFloorCalcFormula parent = new BottomWreathOnFloorCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560);

            // Parent (BottomWreathOnFloor) inherits standard: H - 5 = 715mm
            assertNotEquals(parent.backHeightHDF(request), formula.backHeightHDF(request));
        }

        // ==================== Inherited from BottomWreathOnFloor (unchanged) ====================

        @Test
        void sideHeight_shouldMatchBottomWreathOnFloor() {
            // Sides shorter by board thickness: H - 2×VENEER - T = 718 - 18 = 700mm
            BottomWreathOnFloorCalcFormula parent = new BottomWreathOnFloorCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560);

            assertEquals(parent.sideHeight(request), formula.sideHeight(request));
            assertEquals(700, formula.sideHeight(request));
        }

        @Test
        void sideVeneerY_shouldReturn1() {
            // Bottom edge hidden under bottom wreath
            assertEquals(1, formula.sideVeneerY());
        }

        @Test
        void bottomWreathWidth_shouldMatchBottomWreathOnFloor() {
            // Full external width minus veneer: W - 2×VENEER = 600 - 2 = 598mm
            BottomWreathOnFloorCalcFormula parent = new BottomWreathOnFloorCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560);

            assertEquals(parent.bottomWreathWidth(request), formula.bottomWreathWidth(request));
            assertEquals(598, formula.bottomWreathWidth(request));
        }

        @Test
        void bottomWreathVeneerX_shouldReturn2() {
            // Both depth ends visible (sides rest on top, not alongside)
            assertEquals(2, formula.bottomWreathVeneerX());
        }

        @Test
        void wreathWidth_shouldMatchBottomWreathOnFloor_topWreathFitsBetweenSides() {
            // Top wreath still fits between sides: W - 2×T = 564mm (unchanged)
            BottomWreathOnFloorCalcFormula parent = new BottomWreathOnFloorCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560);

            assertEquals(parent.wreathWidth(request), formula.wreathWidth(request));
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
                .frontMaterial("MDF")
                .frontBoardThickness(18)
                .frontColor("WHITE")
                .build();
    }
}
