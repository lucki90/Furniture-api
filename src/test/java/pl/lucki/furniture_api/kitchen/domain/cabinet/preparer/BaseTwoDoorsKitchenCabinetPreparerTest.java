package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

@DisplayName("BaseTwoDoorsKitchenCabinetPreparer Tests")
class BaseTwoDoorsKitchenCabinetPreparerTest {

    private BaseTwoDoorsKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new BaseTwoDoorsKitchenCabinetPreparer();
    }

    private CabinetRequest createInputRequest(int height) {
        return CabinetRequest.builder()
                .width(600)
                .height(height)
                .depth(530)
                .shelfQuantity(2)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Cabinet type configuration")
    class CabinetTypeConfigTests {

        @Test
        @DisplayName("Should set cabinet type to STANDARD")
        void shouldSetCabinetTypeToStandard() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.STANDARD);
        }

        @Test
        @DisplayName("Should set front type to TWO_DOORS")
        void shouldSetFrontTypeToTwoDoors() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.TWO_DOORS);
        }
    }

    @Nested
    @DisplayName("Base cabinet settings")
    class BaseCabinetSettingsTests {

        @Test
        @DisplayName("Should set covered with counter top to true")
        void shouldSetCoveredWithCounterTopTrue() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isCoveredWithCounterTop()).isTrue();
        }

        @Test
        @DisplayName("Should set hanging to false (base cabinet)")
        void shouldSetHangingFalse() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isHanging()).isFalse();
        }

        @Test
        @DisplayName("Should set hanging on rail to false")
        void shouldSetHangingOnRailFalse() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isHangingOnRail()).isFalse();
        }

        @Test
        @DisplayName("Should set standing on feet to true")
        void shouldSetStandingOnFeetTrue() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isStandingOnFeet()).isTrue();
        }

        @Test
        @DisplayName("Should set need backs to true")
        void shouldSetNeedBacksTrue() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isNeedBacks()).isTrue();
        }

        @Test
        @DisplayName("Should set back in groove to false")
        void shouldSetBackInGrooveFalse() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isBackInGroove()).isFalse();
        }

        @Test
        @DisplayName("Should set front extended to false")
        void shouldSetFrontExtendedFalse() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isFrontExtended()).isFalse();
        }
    }

    @Nested
    @DisplayName("Drawer configuration")
    class DrawerConfigTests {

        @Test
        @DisplayName("Should set drawer quantity to 0")
        void shouldSetDrawerQuantityToZero() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest()).isNotNull();
            assertThat(result.getDrawerRequest().getDrawerQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set drawer model to null")
        void shouldSetDrawerModelToNull() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest().getDrawerModel()).isNull();
        }

        @Test
        @DisplayName("Should set drawer base HDF to false")
        void shouldSetDrawerBaseHdfFalse() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest().isDrawerBaseHdf()).isFalse();
        }
    }

    @Nested
    @DisplayName("Material configuration")
    class MaterialConfigTests {

        @Test
        @DisplayName("Should set box material to CHIPBOARD")
        void shouldSetBoxMaterialToChipboard() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getBoxMaterial())
                    .isEqualTo(MaterialCode.BOARD_CHIPBOARD);
        }

        @Test
        @DisplayName("Should set box board thickness to 18mm")
        void shouldSetBoxBoardThickness18() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getBoxBoardThickness()).isEqualTo(18);
        }

        @Test
        @DisplayName("Should set front board thickness to 18mm")
        void shouldSetFrontBoardThickness18() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getFrontBoardThickness()).isEqualTo(18);
        }
    }

    @Nested
    @DisplayName("Height adjustment")
    class HeightAdjustmentTests {

        @Test
        @DisplayName("Should subtract plinth (100mm) and countertop (40mm) from height")
        void shouldSubtractPlinthAndCountertopFromHeight() {
            // Height 850mm - 100mm (plinth) - 40mm (countertop) = 710mm
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getHeight()).isEqualTo(850 - 100 - 40);
        }

        @Test
        @DisplayName("Should correctly adjust minimum height")
        void shouldCorrectlyAdjustMinimumHeight() {
            // Height 820mm - 140mm = 680mm
            CabinetRequest request = createInputRequest(820);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getHeight()).isEqualTo(680);
        }

        @Test
        @DisplayName("Should correctly adjust maximum height")
        void shouldCorrectlyAdjustMaximumHeight() {
            // Height 870mm - 140mm = 730mm
            CabinetRequest request = createInputRequest(870);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getHeight()).isEqualTo(730);
        }
    }

    @Nested
    @DisplayName("Comparison with one-door preparer")
    class ComparisonTests {

        @Test
        @DisplayName("Two-door preparer should set TWO_DOORS front type (unlike ONE_DOOR)")
        void shouldSetTwoDoorsNotOneDoor() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.TWO_DOORS);
            assertThat(result.getFrontType()).isNotEqualTo(FrontTypeEnum.ONE_DOOR);
        }

        @Test
        @DisplayName("Both preparers should apply same height adjustment formula")
        void shouldApplySameHeightAdjustmentAsOneDoor() {
            // Both one-door and two-door preparers subtract 140mm (100 plinth + 40 countertop)
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            // 850 - 140 = 710
            assertThat(result.getHeight()).isEqualTo(710);
        }
    }

    @Nested
    @DisplayName("Return value")
    class ReturnValueTests {

        @Test
        @DisplayName("Should return the same request object (mutated)")
        void shouldReturnSameRequestObject() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result).isSameAs(request);
        }

        @Test
        @DisplayName("Should preserve original width and depth")
        void shouldPreserveOriginalWidthAndDepth() {
            CabinetRequest request = createInputRequest(850);
            request.setWidth(800);
            request.setDepth(540);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getWidth()).isEqualTo(800);
            assertThat(result.getDepth()).isEqualTo(540);
        }

        @Test
        @DisplayName("Should preserve original shelf quantity")
        void shouldPreserveOriginalShelfQuantity() {
            CabinetRequest request = createInputRequest(850);
            request.setShelfQuantity(4);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isEqualTo(4);
        }
    }
}
