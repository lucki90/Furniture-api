package pl.lucki.furniture_api.domain.board.calculationFormula;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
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
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftValidationException;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Tests for AbstractCabinetTypeCalcFormula using a concrete implementation.
 */
class AbstractCabinetTypeCalcFormulaTest {

    private TestableCabinetTypeCalcFormula formula;

    @BeforeEach
    void setUp() {
        formula = new TestableCabinetTypeCalcFormula();
    }

    @Nested
    class InternalWidth {

        @ParameterizedTest
        @CsvSource({
                "600, 18, 564",   // 600 - (2 * 18) = 564
                "800, 18, 764",   // 800 - (2 * 18) = 764
                "450, 16, 418",   // 450 - (2 * 16) = 418
                "1000, 18, 964",  // 1000 - (2 * 18) = 964
        })
        void internalWidth_shouldCalculateCorrectly(int width, int thickness, int expected) {
            // Arrange
            CabinetRequest request = createRequest(720, width, 560, thickness, false, false, false);

            // Act
            int result = formula.internalWidth(request);

            // Assert
            assertEquals(expected, result);
        }
    }

    @Nested
    class InternalHeight {

        @ParameterizedTest
        @CsvSource({
                "720, 18, 684",   // 720 - (2 * 18) = 684
                "800, 18, 764",   // 800 - (2 * 18) = 764
                "600, 16, 568",   // 600 - (2 * 16) = 568
        })
        void internalHeight_shouldCalculateCorrectly(int height, int thickness, int expected) {
            // Arrange
            CabinetRequest request = createRequest(height, 600, 560, thickness, false, false, false);

            // Act
            int result = formula.internalHeight(request);

            // Assert
            assertEquals(expected, result);
        }
    }

    @Nested
    class InternalDepth {

        @Test
        void internalDepth_withoutBacks_shouldNotSubtractHdf() {
            // Arrange - needBacks = false
            // depth=560, frontThickness=18, FRONT_SHIFT=2
            // baseDepth = 560 - 18 - 2 = 540
            // No HDF adjustment since needBacks=false
            CabinetRequest request = createRequest(720, 600, 560, 18, false, false, false);

            // Act
            int result = formula.internalDepth(request);

            // Assert
            assertEquals(540, result);
        }

        @Test
        void internalDepth_withBacksNotInGroove_shouldSubtractHdfThickness() {
            // Arrange - needBacks = true, not in groove
            // baseDepth = 560 - 18 - 2 = 540
            // HDF_THICKNESS = 3
            // result = 540 - 3 = 537
            CabinetRequest request = createRequest(720, 600, 560, 18, true, false, false);

            // Act
            int result = formula.internalDepth(request);

            // Assert
            assertEquals(537, result);
        }

        @Test
        void internalDepth_withBackInGroove_shouldSubtractGrooveDistance() {
            // Arrange - needBacks = true, backInGroove = true
            // baseDepth = 560 - 18 - 2 = 540
            // HDF_GROOVE_DISTANCE = 20
            // result = 540 - 20 = 520
            CabinetRequest request = createRequest(720, 600, 560, 18, true, true, false);

            // Act
            int result = formula.internalDepth(request);

            // Assert
            assertEquals(520, result);
        }

        @Test
        void internalDepth_withHangingOnRail_shouldSubtractGrooveDistance() {
            // Arrange - needBacks = true, hangingOnRail = true
            // Same calculation as backInGroove
            CabinetRequest request = createRequest(720, 600, 560, 18, true, false, true);

            // Act
            int result = formula.internalDepth(request);

            // Assert
            assertEquals(520, result);
        }
    }

    @Nested
    class SideHeight {

        @ParameterizedTest
        @CsvSource({
                "720, 718",   // 720 - (2 * 1) = 718, VENEER=1
                "800, 798",
                "600, 598",
        })
        void sideHeight_shouldSubtractVeneerFromBothSides(int height, int expected) {
            // Arrange
            CabinetRequest request = createRequest(height, 600, 560, 18, false, false, false);

            // Act
            int result = formula.sideHeight(request);

            // Assert
            assertEquals(expected, result);
        }
    }

    @Nested
    class WreathWidth {

        @ParameterizedTest
        @CsvSource({
                "600, 18, 564",   // Same as internalWidth
                "800, 18, 764",
        })
        void wreathWidth_shouldEqualInternalWidth(int width, int thickness, int expected) {
            // Arrange
            CabinetRequest request = createRequest(720, width, 560, thickness, false, false, false);

            // Act
            int result = formula.wreathWidth(request);

            // Assert
            assertEquals(expected, result);
            assertEquals(formula.internalWidth(request), result);
        }
    }

    @Nested
    class ShelfWidth {

        @Test
        void shelfWidth_shouldBeWreathWidthMinusCutout() {
            // Arrange
            // wreathWidth = 600 - (2 * 18) = 564
            // SHELF_CUTOUT_WIDTH = 1
            // shelfWidth = 564 - 1 = 563
            CabinetRequest request = createRequest(720, 600, 560, 18, false, false, false);

            // Act
            int result = formula.shelfWidth(request);

            // Assert
            assertEquals(563, result);
            assertEquals(formula.wreathWidth(request) - 1, result);
        }
    }

    @Nested
    class BackHdfDimensions {

        @Test
        void backWidthHDF_withoutGroove_shouldSubtractBorderDistance() {
            // Arrange - not in groove
            // width = 600, HDF_BORDER_DISTANCE = 5
            // result = 600 - 5 = 595
            CabinetRequest request = createRequest(720, 600, 560, 18, true, false, false);

            // Act
            int result = formula.backWidthHDF(request);

            // Assert
            assertEquals(595, result);
        }

        @Test
        void backWidthHDF_withBackInGroove_shouldAddGrooveOffset() {
            // Arrange - backInGroove = true
            // wreathWidth = 600 - (2 * 18) = 564
            // HDF_GROOVE_17 = 17
            // result = 564 + 17 = 581
            CabinetRequest request = createRequest(720, 600, 560, 18, true, true, false);

            // Act
            int result = formula.backWidthHDF(request);

            // Assert
            assertEquals(581, result);
        }

        @Test
        void backWidthHDF_withHangingOnRail_shouldAddGrooveOffset() {
            // Arrange - hangingOnRail = true
            CabinetRequest request = createRequest(720, 600, 560, 18, true, false, true);

            // Act
            int result = formula.backWidthHDF(request);

            // Assert
            assertEquals(581, result);
        }

        @Test
        void backHeightHDF_shouldSubtractBorderDistance() {
            // Arrange
            // height = 720, HDF_BORDER_DISTANCE = 5
            // result = 720 - 5 = 715
            CabinetRequest request = createRequest(720, 600, 560, 18, true, false, false);

            // Act
            int result = formula.backHeightHDF(request);

            // Assert
            assertEquals(715, result);
        }
    }

    @Nested
    class HelperMethods {

        @Test
        void veneerAdjustment_shouldMultiplyByVeneerThickness() {
            // VENEER = 1
            assertAll(
                    () -> assertEquals(0, formula.callVeneerAdjustment(0)),
                    () -> assertEquals(1, formula.callVeneerAdjustment(1)),
                    () -> assertEquals(2, formula.callVeneerAdjustment(2)),
                    () -> assertEquals(4, formula.callVeneerAdjustment(4))
            );
        }

        @Test
        void spacingConstants_shouldReturnCorrectValues() {
            assertAll(
                    () -> assertEquals(2, formula.callSpaceBetweenSideAndFront()),
                    () -> assertEquals(4, formula.callVerticallySpaceBetweenTwoFronts()),
                    () -> assertEquals(3, formula.callSpaceBetweenWreathAndFront()),
                    () -> assertEquals(3, formula.callHorizontallySpaceBetweenTwoFronts()),
                    () -> assertEquals(2, formula.callShelfCutoutDepth()),
                    () -> assertEquals(2, formula.callFrontShift()),
                    () -> assertEquals(1, formula.callVeneerThickness()),
                    () -> assertEquals(3, formula.callHdfThickness())
            );
        }
    }

    @Nested
    class GetDrawerQuantityOrThrow {

        @Test
        void getDrawerQuantityOrThrow_withValidDrawerRequest_shouldReturnQuantity() {
            // Arrange
            CabinetRequest request = createRequestWithDrawers(3);

            // Act
            int result = formula.callGetDrawerQuantityOrThrow(request);

            // Assert
            assertEquals(3, result);
        }

        @Test
        void getDrawerQuantityOrThrow_withNullDrawerRequest_shouldThrowException() {
            // Arrange
            CabinetRequest request = createRequest(720, 600, 560, 18, false, false, false);

            // Act & Assert
            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> formula.callGetDrawerQuantityOrThrow(request));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("DrawerRequest is required for drawer calculations", exception.getLogMessage());
        }
    }

    // ==================== HELPER METHODS ====================

    private CabinetRequest createRequest(int height, int width, int depth, int thickness,
            boolean needBacks, boolean backInGroove, boolean hangingOnRail) {
        return CabinetRequest.builder()
                .height(height)
                .width(width)
                .depth(depth)
                .needBacks(needBacks)
                .isBackInGroove(backInGroove)
                .isHangingOnRail(hangingOnRail)
                .materialRequest(MaterialRequest.builder()
                        .boxMaterial("CHIPBOARD")
                        .boxBoardThickness(thickness)
                        .boxColor("WHITE")
                        .frontMaterial("MDF")
                        .frontBoardThickness(18)
                        .frontColor("WHITE")
                        .build())
                .build();
    }

    private CabinetRequest createRequestWithDrawers(int drawerQuantity) {
        return CabinetRequest.builder()
                .height(720)
                .width(600)
                .depth(560)
                .drawerRequest(DrawerRequest.builder()
                        .drawerQuantity(drawerQuantity)
                        .build())
                .materialRequest(MaterialRequest.builder()
                        .boxMaterial("CHIPBOARD")
                        .boxBoardThickness(18)
                        .boxColor("WHITE")
                        .frontMaterial("MDF")
                        .frontBoardThickness(18)
                        .frontColor("WHITE")
                        .build())
                .build();
    }

    /**
     * Concrete implementation for testing abstract class methods.
     */
    private static class TestableCabinetTypeCalcFormula extends AbstractCabinetTypeCalcFormula {

        @Override
        public int sideDepth(CabinetRequest request) {
            return 0; // Not tested here
        }

        @Override
        public int wreathDepth(CabinetRequest request) {
            return 0; // Not tested here
        }

        @Override
        public int shelfDepth(CabinetRequest request) {
            return 0; // Not tested here
        }

        @Override
        public int frontHeight(CabinetRequest request, int veneersNumber) {
            return 0; // Not tested here
        }

        @Override
        public int singleFrontWidth(CabinetRequest request, int veneersNumber) {
            return 0; // Not tested here
        }

        @Override
        public int doubleFrontWidth(CabinetRequest request, int veneersNumber) {
            return 0; // Not tested here
        }

        @Override
        public int drawerXEqualsFrontHeight(CabinetRequest request, int veneerQuantity) {
            return 0; // Not tested here
        }

        // Expose protected methods for testing
        int callVeneerAdjustment(int veneersNumber) {
            return veneerAdjustment(veneersNumber);
        }

        int callSpaceBetweenSideAndFront() {
            return spaceBetweenSideAndFront();
        }

        int callVerticallySpaceBetweenTwoFronts() {
            return verticallySpaceBetweenTwoFronts();
        }

        int callSpaceBetweenWreathAndFront() {
            return spaceBetweenWreathAndFront();
        }

        int callHorizontallySpaceBetweenTwoFronts() {
            return horizontallySpaceBetweenTwoFronts();
        }

        @Override
        public int frontHeight(int externalHeight, int boardThickness, int veneerQuantity, boolean isHanging,
                boolean isFrontExtended) {
            return 0;
        }

        int callShelfCutoutDepth() {
            return shelfCutoutDepth();
        }

        int callFrontShift() {
            return frontShift();
        }

        int callVeneerThickness() {
            return veneerThickness();
        }

        int callHdfThickness() {
            return hdfThickness();
        }

        int callGetDrawerQuantityOrThrow(CabinetRequest request) {
            return getDrawerQuantityOrThrow(request);
        }
    }
}
