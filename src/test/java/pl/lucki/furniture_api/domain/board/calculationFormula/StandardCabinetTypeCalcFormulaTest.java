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
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.support.TestMaterialRequestFactory;

/**
 * Tests for StandardCabinetTypeCalcFormula. Standard cabinets have external sides visible from outside.
 */
class StandardCabinetTypeCalcFormulaTest {

    private StandardCabinetTypeCalcFormula formula;

    @BeforeEach
    void setUp() {
        formula = new StandardCabinetTypeCalcFormula();
    }

    private CabinetRequest createRequest(int height, int width, int depth,
            boolean needBacks, boolean backInGroove, boolean hangingOnRail, boolean hanging) {
        return CabinetRequest.builder()
                .height(height)
                .width(width)
                .depth(depth)
                .needBacks(needBacks)
                .isBackInGroove(backInGroove)
                .isHangingOnRail(hangingOnRail)
                .isHanging(hanging)
                .materialRequest(TestMaterialRequestFactory.defaults())
                .build();
    }

    private CabinetRequest createRequestWithHangingExtendedFront(int height, int width, int depth) {
        return CabinetRequest.builder()
                .height(height)
                .width(width)
                .depth(depth)
                .isHanging(true)
                .isFrontExtended(true)
                .materialRequest(TestMaterialRequestFactory.defaults())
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
                .materialRequest(TestMaterialRequestFactory.defaults())
                .build();
    }

    @Nested
    class SideDepth {

        @Test
        void sideDepth_withoutBacks_shouldCalculateBaseDepth() {
            // Arrange - needBacks = false
            // depth=560, frontThickness=18, FRONT_SHIFT=2, VENEER=1
            // result = 560 - 18 - 2 - 1 = 539
            CabinetRequest request = createRequest(720, 600, 560, false, false, false, false);

            // Act
            int result = formula.sideDepth(request);

            // Assert
            assertEquals(539, result);
        }

        @Test
        void sideDepth_withBacksNotInGroove_shouldSubtractHdfThickness() {
            // Arrange - needBacks = true, standard back mounting
            // baseDepth = 560 - 18 - 2 - 1 = 539
            // HDF_THICKNESS = 3
            // result = 539 - 3 = 536
            CabinetRequest request = createRequest(720, 600, 560, true, false, false, false);

            // Act
            int result = formula.sideDepth(request);

            // Assert
            assertEquals(536, result);
        }

        @Test
        void sideDepth_withBackInGroove_shouldNotSubtractHdfThickness() {
            // Arrange - needBacks = true, backInGroove = true
            // When back is in groove, side depth is NOT reduced by HDF thickness
            // result = 560 - 18 - 2 - 1 = 539
            CabinetRequest request = createRequest(720, 600, 560, true, true, false, false);

            // Act
            int result = formula.sideDepth(request);

            // Assert
            assertEquals(539, result);
        }

        @Test
        void sideDepth_withHangingOnRail_shouldNotSubtractHdfThickness() {
            // Arrange - needBacks = true, hangingOnRail = true
            CabinetRequest request = createRequest(720, 600, 560, true, false, true, false);

            // Act
            int result = formula.sideDepth(request);

            // Assert
            assertEquals(539, result);
        }
    }

    @Nested
    class WreathDepth {

        @Test
        void wreathDepth_withoutBacks_shouldCalculateBaseDepth() {
            // Arrange
            // depth=560, frontThickness=18, FRONT_SHIFT=2, VENEER=1
            // result = 560 - 18 - 2 - 1 = 539
            CabinetRequest request = createRequest(720, 600, 560, false, false, false, false);

            // Act
            int result = formula.wreathDepth(request);

            // Assert
            assertEquals(539, result);
        }

        @Test
        void wreathDepth_withBacksNotInGroove_shouldSubtractHdfThickness() {
            // Arrange
            // baseDepth = 539, HDF_THICKNESS = 3
            // result = 539 - 3 = 536
            CabinetRequest request = createRequest(720, 600, 560, true, false, false, false);

            // Act
            int result = formula.wreathDepth(request);

            // Assert
            assertEquals(536, result);
        }

        @Test
        void wreathDepth_withBackInGroove_shouldSubtractGrooveDistance() {
            // Arrange
            // baseDepth = 539, HDF_GROOVE_DISTANCE = 20
            // result = 539 - 20 = 519
            CabinetRequest request = createRequest(720, 600, 560, true, true, false, false);

            // Act
            int result = formula.wreathDepth(request);

            // Assert
            assertEquals(519, result);
        }

        @Test
        void wreathDepth_withHangingOnRail_shouldSubtractGrooveDistance() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, true, false, true, false);

            // Act
            int result = formula.wreathDepth(request);

            // Assert
            assertEquals(519, result);
        }
    }

    @Nested
    class ShelfDepth {

        @Test
        void shelfDepth_shouldBeWreathDepthMinusCutout() {
            // Arrange
            // wreathDepth = 536 (with backs, not in groove)
            // SHELF_CUTOUT_DEPTH = 2
            // result = 536 - 2 = 534
            CabinetRequest request = createRequest(720, 600, 560, true, false, false, false);

            // Act
            int shelfDepth = formula.shelfDepth(request);
            int wreathDepth = formula.wreathDepth(request);

            // Assert
            assertEquals(wreathDepth - 2, shelfDepth);
            assertEquals(534, shelfDepth);
        }
    }

    @Nested
    class FrontHeight {

        @Test
        void frontHeight_withoutVeneer_shouldCalculateCorrectly() {
            // Arrange - veneersNumber = 0 (varnished front)
            // height=720, SPACE_BETWEEN_WREATH_AND_FRONT=3
            // result = 720 - (2 * 3) - 0 = 714
            CabinetRequest request = createRequest(720, 600, 560, false, false, false, false);

            // Act
            int result = formula.frontHeight(request, 0);

            // Assert
            assertEquals(714, result);
        }

        @Test
        void frontHeight_withVeneer_shouldSubtractVeneerAdjustment() {
            // Arrange - veneersNumber = 2
            // height=720, SPACE_BETWEEN_WREATH_AND_FRONT=3, VENEER=1
            // result = 720 - (2 * 3) - (2 * 1) = 712
            CabinetRequest request = createRequest(720, 600, 560, false, false, false, false);

            // Act
            int result = formula.frontHeight(request, 2);

            // Assert
            assertEquals(712, result);
        }

        @Test
        void frontHeight_withExtendedFront_shouldAddExtendedFrontOffset() {
            // Arrange - hanging cabinet with extended front
            // base = 720 - 6 = 714
            // EXTENDED_FRONT = 23
            // result = 714 + 23 = 737
            CabinetRequest request = createRequestWithHangingExtendedFront(720, 600, 560);

            // Act
            int result = formula.frontHeight(request, 0);

            // Assert
            assertEquals(737, result);
        }

        @Test
        void frontHeight_hangingWithoutExtendedFront_shouldNotAddOffset() {
            // Arrange - hanging but not extended
            CabinetRequest request = CabinetRequest.builder()
                    .height(720)
                    .width(600)
                    .depth(560)
                    .isHanging(true)
                    .isFrontExtended(false)
                    .materialRequest(TestMaterialRequestFactory.defaults())
                    .build();

            // Act
            int result = formula.frontHeight(request, 0);

            // Assert
            assertEquals(714, result); // No extended offset
        }
    }

    @Nested
    class SingleFrontWidth {

        @ParameterizedTest
        @CsvSource({
                "600, 0, 596",   // 600 - (2 * 2) - 0 = 596
                "600, 2, 594",   // 600 - (2 * 2) - 2 = 594
                "800, 0, 796",   // 800 - (2 * 2) - 0 = 796
                "800, 2, 794",   // 800 - (2 * 2) - 2 = 794
        })
        void singleFrontWidth_shouldCalculateCorrectly(int width, int veneers, int expected) {
            // Arrange
            CabinetRequest request = createRequest(720, width, 560, false, false, false, false);

            // Act
            int result = formula.singleFrontWidth(request, veneers);

            // Assert
            assertEquals(expected, result);
        }
    }

    // ==================== HELPER METHODS ====================

    @Nested
    class DoubleFrontWidth {

        @ParameterizedTest
        @CsvSource({
                "600, 0, 296",   // (600 - 4 - 2 - 0) / 2 = 297
                "600, 2, 294",   // (600 - 4 - 2 - 4) / 2 = 295
                "800, 0, 396",   // (800 - 4 - 2 - 0) / 2 = 397
        })
        void doubleFrontWidth_shouldCalculateCorrectly(int width, int veneers, int expected) {
            // Arrange
            // SPACE_BETWEEN_SIDE_AND_FRONT = 2, SPACE_BETWEEN_TWO_FRONTS = 2
            CabinetRequest request = createRequest(720, width, 560, false, false, false, false);

            // Act
            int result = formula.doubleFrontWidth(request, veneers);

            // Assert
            assertEquals(expected, result);
        }
    }

    @Nested
    class DrawerXEqualsFrontHeight {

        @Test
        void drawerXEqualsFrontHeight_withSingleDrawer_shouldCalculateCorrectly() {
            // Arrange - 1 drawer
            // = (720 - 6) / 1 = 714
            CabinetRequest request = createRequestWithDrawers(720, 600, 560, 1);

            // Act
            int result = formula.drawerXEqualsFrontHeight(request, 0);

            // Assert
            assertEquals(714, result);
        }

        @Test
        void drawerXEqualsFrontHeight_withMultipleDrawers_shouldDivideHeight() {
            // Arrange - 3 drawers
            // height=720, SPACE_BETWEEN_SIDE_AND_FRONT=2, SPACE_BETWEEN_TWO_DRAWERS=3
            // (720 - 4 - (2*3)) / 3 = (720 - 4 - 6) / 3 = 710 / 3 = 236
            CabinetRequest request = createRequestWithDrawers(720, 600, 560, 3);

            // Act
            int result = formula.drawerXEqualsFrontHeight(request, 0);

            // Assert
            assertEquals(236, result);
        }

        @Test
        void drawerXEqualsFrontHeight_withVeneer_shouldSubtractVeneerAdjustment() {
            //(TOTAL_HEIGT -(2*SPACE_BETWEEN_WREATH_AND_FRONT) - ((DRAWE_QUANTITY-1)*horizontallySpaceBetweenTwoFronts))/drawerQuantity) - veneerQuantity * veneerThickness
            //((720 - (2*3) - (2*3))/2) - 2
            CabinetRequest request = createRequestWithDrawers(720, 600, 560, 2);

            // Act
            int result = formula.drawerXEqualsFrontHeight(request, 2);

            // Assert
            // //((720 - (2*3) - (2*3))/2) - 2 = 353
            assertEquals(353, result);
        }

        @Test
        void drawerXEqualsFrontHeight_withNullDrawerRequest_shouldThrowException() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false, false);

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
            CabinetRequest request = createRequest(720, 600, 560, false, false, false, false);

            // Act
            int result = formula.internalWidth(request);

            // Assert - 600 - (2 * 18) = 564
            assertEquals(564, result);
        }

        @Test
        void internalHeight_shouldUseBaseImplementation() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false, false);

            // Act
            int result = formula.internalHeight(request);

            // Assert - 720 - (2 * 18) = 684
            assertEquals(684, result);
        }

        @Test
        void sideHeight_shouldUseBaseImplementation() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, false, false, false, false);

            // Act
            int result = formula.sideHeight(request);

            // Assert - 720 - (2 * 1) = 718
            assertEquals(718, result);
        }
    }

    // ==================== MIXED_LOW_TOP DRAWER LAYOUT ====================

    @Nested
    class DrawerMixedLowTopFrontHeights {

        private CabinetRequest createRequestWithDrawers(int height, int drawerQty) {
            return CabinetRequest.builder()
                    .height(height)
                    .width(600)
                    .depth(560)
                    .materialRequest(TestMaterialRequestFactory.defaults())
                    .drawerRequest(DrawerRequest.builder().drawerQuantity(drawerQty).build())
                    .build();
        }

        @Test
        void mixedLowTop_3drawers_default141_lakier_shouldMatchBookSpec() {
            // Reference case from book Wasiak v.2.3 str. 166:
            //   H=720, qty=3, lowExternal=141, veneers=0 (lakier)
            //   totalSpaces = 2*3 + 2*3 = 12; totalExternal = 708
            //   highExternal = (708 - 141) / 2 = 283
            //   plates: [141, 283, 283]
            CabinetRequest req = createRequestWithDrawers(720, 3);

            var heights = formula.drawerMixedLowTopFrontHeights(req, 0, 141);

            assertEquals(3, heights.size());
            assertEquals(141, heights.get(0));
            assertEquals(283, heights.get(1));
            assertEquals(283, heights.get(2));
        }

        @Test
        void mixedLowTop_3drawers_okleinowany_shouldSubtractVeneer() {
            // Same case but veneers=2 (oklejony) → plates 2mm smaller
            CabinetRequest req = createRequestWithDrawers(720, 3);

            var heights = formula.drawerMixedLowTopFrontHeights(req, 2, 141);

            assertEquals(3, heights.size());
            assertEquals(139, heights.get(0));   // 141 - 2
            assertEquals(281, heights.get(1));   // 283 - 2
            assertEquals(281, heights.get(2));
        }

        @Test
        void mixedLowTop_4drawers_shouldDistributeRemainderAcrossThreeTallFronts() {
            // H=720, qty=4, lowExternal=141, veneers=0
            //   totalSpaces = 2*3 + 3*3 = 15; totalExternal = 705
            //   highExternal = (705 - 141) / 3 = 188
            CabinetRequest req = createRequestWithDrawers(720, 4);

            var heights = formula.drawerMixedLowTopFrontHeights(req, 0, 141);

            assertEquals(4, heights.size());
            assertEquals(141, heights.get(0));
            assertEquals(188, heights.get(1));
            assertEquals(188, heights.get(2));
            assertEquals(188, heights.get(3));
        }

        @Test
        void mixedLowTop_2drawers_shouldAllocateOneTallOnly() {
            // qty=2 → 1 low + 1 high
            // H=720, totalSpaces = 6 + 3 = 9, totalExternal = 711, highExternal = 711-141 = 570
            CabinetRequest req = createRequestWithDrawers(720, 2);

            var heights = formula.drawerMixedLowTopFrontHeights(req, 0, 141);

            assertEquals(2, heights.size());
            assertEquals(141, heights.get(0));
            assertEquals(570, heights.get(1));
        }

        @Test
        void mixedLowTop_drawerQty1_shouldThrow() {
            CabinetRequest req = createRequestWithDrawers(720, 1);

            assertThrows(BoardServiceException.class,
                    () -> formula.drawerMixedLowTopFrontHeights(req, 0, 141));
        }

        @Test
        void mixedLowTop_invalidLowHeightZero_shouldThrow() {
            CabinetRequest req = createRequestWithDrawers(720, 3);

            assertThrows(BoardServiceException.class,
                    () -> formula.drawerMixedLowTopFrontHeights(req, 0, 0));
        }

        @Test
        void mixedLowTop_cabinetTooShort_shouldThrow() {
            // H=140 < lowExternal=141 → impossible
            CabinetRequest req = createRequestWithDrawers(140, 3);

            assertThrows(BoardServiceException.class,
                    () -> formula.drawerMixedLowTopFrontHeights(req, 0, 141));
        }
    }
}
