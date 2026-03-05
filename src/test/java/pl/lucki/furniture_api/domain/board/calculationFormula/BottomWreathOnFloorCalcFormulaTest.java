package pl.lucki.furniture_api.domain.board.calculationFormula;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;

/**
 * Tests for BottomWreathOnFloorCalcFormula.
 *
 * <p>Formula differences from Standard (for 600×720mm cabinet, T=18mm):</p>
 * <ul>
 *   <li>sideHeight: 700mm (Standard: 718mm) — shorter by board thickness T=18mm</li>
 *   <li>sideVeneerY: 1 (Standard: 2) — only top edge, bottom hidden under bottom wreath</li>
 *   <li>bottomWreathWidth: 598mm (Standard wreathWidth: 564mm) — full width W-2×VENEER</li>
 *   <li>bottomWreathVeneerX: 2 (Standard: 0) — both depth ends visible</li>
 * </ul>
 */
class BottomWreathOnFloorCalcFormulaTest {

    private BottomWreathOnFloorCalcFormula formula;

    @BeforeEach
    void setUp() {
        formula = new BottomWreathOnFloorCalcFormula();
    }

    // ==================== SIDE HEIGHT ====================

    @Nested
    class SideHeight {

        @Test
        void sideHeight_shouldBeReducedByBoardThickness() {
            // Arrange - Standard sideHeight = H - 2×VENEER = 720 - 2 = 718
            // BottomOnFloor: 718 - T = 718 - 18 = 700
            // Formula: super.sideHeight() - boxBoardThickness = (H - 2×VENEER) - T
            CabinetRequest request = createRequest(720, 600, 560, false, false);

            // Act
            int result = formula.sideHeight(request);

            // Assert
            assertEquals(700, result);
        }

        @Test
        void sideHeight_differentHeight_shouldBeReducedByBoardThickness() {
            // H=870, T=18, VENEER=1 → standard = 868, new = 868 - 18 = 850
            CabinetRequest request = createRequest(870, 600, 560, false, false);

            int result = formula.sideHeight(request);

            assertEquals(850, result);
        }

        @Test
        void sideHeight_shouldBeExactlyStandardMinusThickness() {
            // Verify the relationship: BottomOnFloor.sideHeight = Standard.sideHeight - T
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560, false, false);
            int thickness = request.getMaterialRequest().getBoxBoardThickness(); // 18

            int standardHeight = standard.sideHeight(request);
            int newHeight = formula.sideHeight(request);

            assertEquals(standardHeight - thickness, newHeight);
        }
    }

    // ==================== SIDE VENEER Y ====================

    @Nested
    class SideVeneerY {

        @Test
        void sideVeneerY_shouldReturnOne() {
            // Bottom edge hidden under bottom wreath → only top edge needs veneer
            assertEquals(1, formula.sideVeneerY());
        }
    }

    // ==================== BOTTOM WREATH WIDTH ====================

    @Nested
    class BottomWreathWidth {

        @Test
        void bottomWreathWidth_shouldBeFullWidthMinusVeneer() {
            // W=600, VENEER=1 → 600 - 2×1 = 598
            // Standard wreathWidth = W - 2×T = 600 - 36 = 564 (34mm narrower)
            CabinetRequest request = createRequest(720, 600, 560, false, false);

            int result = formula.bottomWreathWidth(request);

            assertEquals(598, result);
        }

        @Test
        void bottomWreathWidth_600mm_shouldBe598mm() {
            CabinetRequest request = createRequest(720, 600, 560, false, false);

            assertEquals(598, formula.bottomWreathWidth(request));
        }

        @Test
        void bottomWreathWidth_800mm_shouldBe798mm() {
            CabinetRequest request = createRequest(720, 800, 560, false, false);

            assertEquals(798, formula.bottomWreathWidth(request));
        }

        @Test
        void bottomWreathWidth_shouldBeWiderThanStandardWreathWidth() {
            // Bottom wreath (full width) vs standard wreath (between sides)
            // Difference: W - 2×VENEER vs W - 2×T = difference of 2T - 2×VENEER = 36 - 2 = 34mm
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();
            CabinetRequest request = createRequest(720, 600, 560, false, false);

            int bottomWreathWidth = formula.bottomWreathWidth(request);
            int standardWreathWidth = standard.wreathWidth(request);

            assertEquals(bottomWreathWidth, standardWreathWidth + 34);
        }
    }

    // ==================== BOTTOM WREATH VENEER X ====================

    @Nested
    class BottomWreathVeneerX {

        @Test
        void bottomWreathVeneerX_shouldReturnTwo() {
            // Both short ends (depth direction) are visible — sides rest on top, not alongside
            assertEquals(2, formula.bottomWreathVeneerX());
        }
    }

    // ==================== INHERITED METHODS (unchanged from Standard) ====================

    @Nested
    class InheritedFromStandard {

        @Test
        void sideDepth_withoutBacks_shouldMatchStandard() {
            // depth=560, frontThickness=18, FRONT_SHIFT=2, VENEER=1 → 560 - 18 - 2 - 1 = 539
            CabinetRequest request = createRequest(720, 600, 560, false, false);
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();

            assertEquals(standard.sideDepth(request), formula.sideDepth(request));
        }

        @Test
        void wreathWidth_shouldMatchStandard_fitsBeweenSides() {
            // Top wreath still fits between sides: W - 2×T = 600 - 36 = 564
            CabinetRequest request = createRequest(720, 600, 560, false, false);
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();

            assertEquals(standard.wreathWidth(request), formula.wreathWidth(request));
        }

        @Test
        void wreathDepth_shouldMatchStandard() {
            CabinetRequest request = createRequest(720, 600, 560, false, false);
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();

            assertEquals(standard.wreathDepth(request), formula.wreathDepth(request));
        }

        @Test
        void shelfWidth_shouldMatchStandard_shelvesFitBetweenSides() {
            // Shelves still fit between sides: wreathWidth - 1 = 563
            CabinetRequest request = createRequest(720, 600, 560, false, false);
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();

            assertEquals(standard.shelfWidth(request), formula.shelfWidth(request));
        }

        @Test
        void frontHeight_shouldMatchStandard() {
            CabinetRequest request = createRequest(720, 600, 560, false, false);
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();

            assertEquals(standard.frontHeight(request, 2), formula.frontHeight(request, 2));
        }

        @Test
        void internalWidth_shouldMatchStandard() {
            CabinetRequest request = createRequest(720, 600, 560, false, false);
            StandardCabinetTypeCalcFormula standard = new StandardCabinetTypeCalcFormula();

            assertEquals(standard.internalWidth(request), formula.internalWidth(request));
        }
    }

    // ==================== HELPER METHODS ====================

    private CabinetRequest createRequest(int height, int width, int depth,
            boolean needBacks, boolean backInGroove) {
        return CabinetRequest.builder()
                .height(height)
                .width(width)
                .depth(depth)
                .needBacks(needBacks)
                .isBackInGroove(backInGroove)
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
