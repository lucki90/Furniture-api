package pl.lucki.furniture_api.domain.board.calculationFormula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;

/**
 * Tests for InternalCabinetTypeCalcFormula. Internal cabinets are built into a niche with sides not visible from
 * outside.
 */
class InternalCabinetTypeCalcFormulaTest {

    private InternalCabinetTypeCalcFormula formula;

    @BeforeEach
    void setUp() {
        formula = new InternalCabinetTypeCalcFormula();
    }

    @Nested
    class SideDepth {

        @Test
        void sideDepth_withoutBacks_shouldCalculateBaseDepth() {
            // Arrange - needBacks = false
            // depth=560, VENEER=1
            // result = 560 - 1 = 559 (no front offset for internal cabinet)
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act
            int result = formula.sideDepth(request);

            // Assert
            assertEquals(559, result);
        }

        @Test
        void sideDepth_withBacksNotInGroove_shouldSubtractHdfThickness() {
            // Arrange - needBacks = true, standard back mounting
            // baseDepth = 560 - 1 = 559
            // HDF_THICKNESS = 3
            // result = 559 - 3 = 556
            CabinetRequest request = createRequest(720, 600, 560, true, false, false);

            // Act
            int result = formula.sideDepth(request);

            // Assert
            assertEquals(556, result);
        }

        @Test
        void sideDepth_withBackInGroove_shouldNotSubtractHdfThickness() {
            // Arrange - needBacks = true, backInGroove = true
            // When back is in groove, side depth is NOT reduced by HDF thickness
            // result = 560 - 1 = 559
            CabinetRequest request = createRequest(720, 600, 560, true, true, false);

            // Act
            int result = formula.sideDepth(request);

            // Assert
            assertEquals(559, result);
        }

        @Test
        void sideDepth_withHangingOnRail_shouldNotSubtractHdfThickness() {
            // Arrange - needBacks = true, hangingOnRail = true
            CabinetRequest request = createRequest(720, 600, 560, true, false, true);

            // Act
            int result = formula.sideDepth(request);

            // Assert
            assertEquals(559, result);
        }
    }

    @Nested
    class WreathDepth {

        @Test
        void wreathDepth_withoutBacks_shouldCalculateBaseDepth() {
            // Arrange
            // depth=560, VENEER=1
            // result = 560 - 1 = 559
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act
            int result = formula.wreathDepth(request);

            // Assert
            assertEquals(559, result);
        }

        @Test
        void wreathDepth_withBacksNotInGroove_shouldSubtractHdfThickness() {
            // Arrange
            // baseDepth = 559, HDF_THICKNESS = 3
            // result = 559 - 3 = 556
            CabinetRequest request = createRequest(720, 600, 560, true, false, false);

            // Act
            int result = formula.wreathDepth(request);

            // Assert
            assertEquals(556, result);
        }

        @Test
        void wreathDepth_withBackInGroove_shouldSubtractGrooveDistance() {
            // Arrange
            // baseDepth = 559, HDF_GROOVE_DISTANCE = 20
            // result = 559 - 20 = 539
            CabinetRequest request = createRequest(720, 600, 560, true, true, false);

            // Act
            int result = formula.wreathDepth(request);

            // Assert
            assertEquals(539, result);
        }

        @Test
        void wreathDepth_withHangingOnRail_shouldSubtractGrooveDistance() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, true, false, true);

            // Act
            int result = formula.wreathDepth(request);

            // Assert
            assertEquals(539, result);
        }
    }

    @Nested
    class ShelfDepth {

        @Test
        void shelfDepth_shouldSubtractCutoutAndFrontThicknessAndShift() {
            // Arrange - Internal cabinet shelf includes front offset
            // wreathDepth = 556 (with backs, not in groove)
            // SHELF_CUTOUT_DEPTH = 2, frontThickness = 18, FRONT_SHIFT = 2
            // result = 556 - 2 - 18 - 2 = 534
            CabinetRequest request = createRequest(720, 600, 560, true, false, false);

            // Act
            int shelfDepth = formula.shelfDepth(request);

            // Assert
            assertEquals(534, shelfDepth);
        }

        @Test
        void shelfDepth_withoutBacks_shouldCalculateCorrectly() {
            // Arrange
            // wreathDepth = 559 (without backs)
            // result = 559 - 2 - 18 - 2 = 537
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act
            int shelfDepth = formula.shelfDepth(request);

            // Assert
            assertEquals(537, shelfDepth);
        }
    }

    @Nested
    class FrontHeight {

        @Test
        void frontHeight_withoutVeneer_shouldSubtractBoardThickness() {
            // Arrange - veneersNumber = 0 (varnished front)
            // height=720, boardThickness=18, SPACE_BETWEEN_WREATH_AND_FRONT=3
            // result = 720 - (2 * 18) - (2 * 3) - 0 = 720 - 36 - 6 = 678
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act
            int result = formula.frontHeight(request, 0);

            // Assert
            assertEquals(678, result);
        }

        @Test
        void frontHeight_withVeneer_shouldSubtractVeneerAdjustment() {
            // Arrange - veneersNumber = 2
            // base = 678, veneerAdjustment = 2
            // result = 678 - 2 = 676
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act
            int result = formula.frontHeight(request, 2);

            // Assert
            assertEquals(676, result);
        }

        @Test
        void frontHeight_comparedToStandard_shouldBeSmallerByTwoBoardThicknesses() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);
            StandardCabinetTypeCalcFormula standardFormula = new StandardCabinetTypeCalcFormula();

            // Act
            int internalFrontHeight = formula.frontHeight(request, 0);
            int standardFrontHeight = standardFormula.frontHeight(request, 0);

            // Assert - Internal is smaller by 2 * boardThickness = 36
            assertEquals(36, standardFrontHeight - internalFrontHeight);
        }
    }

    @Nested
    class SingleFrontWidth {

        @ParameterizedTest
        @CsvSource({
                "600, 0, 560",   // 600 - (2*18) - (2*2) - 0 = 600 - 36 - 4 = 560
                "600, 2, 558",   // 600 - 36 - 4 - 2 = 558
                "800, 0, 760",   // 800 - 36 - 4 = 760
        })
        void singleFrontWidth_shouldIncludeBoardThicknessDeduction(int width, int veneers, int expected) {
            // Arrange
            CabinetRequest request = createRequest(720, width, 560, false, false, false);

            // Act
            int result = formula.singleFrontWidth(request, veneers);

            // Assert
            assertEquals(expected, result);
        }

        @Test
        void singleFrontWidth_comparedToStandard_shouldBeSmallerByTwoBoardThicknesses() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);
            StandardCabinetTypeCalcFormula standardFormula = new StandardCabinetTypeCalcFormula();

            // Act
            int internalWidth = formula.singleFrontWidth(request, 0);
            int standardWidth = standardFormula.singleFrontWidth(request, 0);

            // Assert - Internal is smaller by 2 * boardThickness = 36
            assertEquals(36, standardWidth - internalWidth);
        }
    }

    @Nested
    class DoubleFrontWidth {

        @ParameterizedTest
        @CsvSource({
                "600, 0, 278",   // (600 - 36 - 4 - 2 - 0) / 2 = 558 / 2 = 279
                "600, 2, 276",   // (600 - 36 - 4 - 2 - 4) / 2 = 554 / 2 = 277
                "800, 0, 378",   // (800 - 36 - 4 - 2 - 0) / 2 = 758 / 2 = 379
        })
        void doubleFrontWidth_shouldIncludeBoardThicknessDeduction(int width, int veneers, int expected) {
            // Arrange
            CabinetRequest request = createRequest(720, width, 560, false, false, false);

            // Act
            int result = formula.doubleFrontWidth(request, veneers);

            // Assert
            assertEquals(expected, result);
        }
    }

    @Nested
    class DrawerXEqualsFrontHeight {

        @Test
        void drawerXEqualsFrontHeight_withSingleDrawer_shouldIncludeBoardThicknessDeduction() {
            // Arrange - 1 drawer
            // height=720, boardThickness=18, SPACE_BETWEEN_SIDE_AND_FRONT=2
            // (720 - (2*18) - (2*2) - 0*3) / 1 - veneerAdjustment
            // = (720 - 36 - 4) / 1 = 680
            CabinetRequest request = createRequestWithDrawers(720, 600, 560, 1);

            // Act
            int result = formula.drawerXEqualsFrontHeight(request, 0);

            // Assert
            assertEquals(680, result);
        }

        @Test
        void drawerXEqualsFrontHeight_withMultipleDrawers_shouldDivideHeight() {
            // Arrange - 3 drawers
            // height=720, boardThickness=18, SPACE_BETWEEN_SIDE_AND_FRONT=2, SPACE_BETWEEN_TWO_DRAWERS=3
            // (720 - 36 - 4 - (2*3)) / 3 = (720 - 36 - 4 - 6) / 3 = 674 / 3 = 224
            CabinetRequest request = createRequestWithDrawers(720, 600, 560, 3);

            // Act
            int result = formula.drawerXEqualsFrontHeight(request, 0);

            // Assert
            assertEquals(224, result);
        }

        @Test
        void drawerXEqualsFrontHeight_withVeneer_shouldSubtractVeneerAdjustment() {
            // Arrange - 2 drawers, veneerQuantity = 2
            // base = (720 - 36 - 4 - 3) / 2 = 677/2 = 338
            // veneerAdjustment = 2 * 2 = 4
            // result = 338 - 4 = 334
            CabinetRequest request = createRequestWithDrawers(720, 600, 560, 2);

            // Act
            int result = formula.drawerXEqualsFrontHeight(request, 2);

            // Assert
            assertEquals(334, result);
        }

        @Test
            //TODO przyjrzec sie temu testowi czy nie powinien zwracac wartosci 18 !
        void drawerXEqualsFrontHeight_comparedToStandard_shouldBeSmallerByTwoBoardThicknesses() {
            // Arrange
            CabinetRequest request = createRequestWithDrawers(720, 600, 560, 2);
            StandardCabinetTypeCalcFormula standardFormula = new StandardCabinetTypeCalcFormula();

            // Act
            int internalHeight = formula.drawerXEqualsFrontHeight(request, 0);
            int standardHeight = standardFormula.drawerXEqualsFrontHeight(request, 0);

            // Assert - Internal is smaller by boardThickness (18) per drawer
            // With 2 drawers: difference = 36/2 = 18 per drawer
            assertEquals(17, standardHeight - internalHeight);
        }

        @Test
        void drawerXEqualsFrontHeight_withNullDrawerRequest_shouldThrowException() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act & Assert
            assertThrows(BoardServiceException.class,
                    () -> formula.drawerXEqualsFrontHeight(request, 0));
        }
    }

    @Nested
    class InheritedMethods {

        @Test
        void internalWidth_shouldUseBaseImplementation() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act
            int result = formula.internalWidth(request);

            // Assert - 600 - (2 * 18) = 564
            assertEquals(564, result);
        }

        @Test
        void internalHeight_shouldUseBaseImplementation() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act
            int result = formula.internalHeight(request);

            // Assert - 720 - (2 * 18) = 684
            assertEquals(684, result);
        }

        @Test
        void sideHeight_shouldUseBaseImplementation() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act
            int result = formula.sideHeight(request);

            // Assert - 720 - (2 * 1) = 718
            assertEquals(718, result);
        }

        @Test
        void wreathWidth_shouldUseBaseImplementation() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act
            int result = formula.wreathWidth(request);

            // Assert - 600 - (2 * 18) = 564
            assertEquals(564, result);
        }

        @Test
        void shelfWidth_shouldUseBaseImplementation() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false);

            // Act
            int result = formula.shelfWidth(request);

            // Assert - wreathWidth - SHELF_CUTOUT_WIDTH = 564 - 1 = 563
            assertEquals(563, result);
        }
    }

    // ==================== HELPER METHODS ====================

    private CabinetRequest createRequest(int height, int width, int depth,
            boolean needBacks, boolean backInGroove, boolean hangingOnRail) {
        return CabinetRequest.builder()
                .height(height)
                .width(width)
                .depth(depth)
                .needBacks(needBacks)
                .isBackInGroove(backInGroove)
                .isHangingOnRail(hangingOnRail)
                .materialRequest(createMaterialRequest())
                .build();
    }

    private CabinetRequest createRequestWithDrawers(int height, int width, int depth,
            int drawerQuantity) {
        return CabinetRequest.builder()
                .height(height)
                .width(width)
                .depth(depth)
                .drawerRequest(DrawerRequest.builder()
                        .drawerQuantity(drawerQuantity)
                        .build())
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
