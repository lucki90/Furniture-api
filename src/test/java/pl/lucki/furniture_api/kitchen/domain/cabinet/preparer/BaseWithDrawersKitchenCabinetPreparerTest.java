package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

@DisplayName("BaseWithDrawersKitchenCabinetPreparer Tests")
class BaseWithDrawersKitchenCabinetPreparerTest {

    private BaseWithDrawersKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new BaseWithDrawersKitchenCabinetPreparer();
    }

    private CabinetRequest createInputRequest(int height) {
        return CabinetRequest.builder()
                .width(450)
                .height(height)
                .depth(530)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private CabinetRequest createInputRequestWithDrawer(int height, int drawerQuantity, DrawerModelEnum model) {
        return CabinetRequest.builder()
                .width(450)
                .height(height)
                .depth(530)
                .materialRequest(MaterialRequest.builder().build())
                .drawerRequest(DrawerRequest.builder()
                        .drawerQuantity(drawerQuantity)
                        .drawerModel(model)
                        .drawerBaseHdf(true)
                        .build())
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
        @DisplayName("Should set front type to DRAWER")
        void shouldSetFrontTypeToDrawer() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.DRAWER);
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

        @Test
        @DisplayName("Should set shelf quantity to 0 (drawer cabinet has no shelves)")
        void shouldSetShelfQuantityToZero() {
            CabinetRequest request = createInputRequest(850);
            request.setShelfQuantity(5); // should be overwritten

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isZero();
        }
    }

    @Nested
    @DisplayName("Drawer configuration")
    class DrawerConfigTests {

        @Test
        @DisplayName("Should set default drawer quantity to 3 when no drawer request")
        void shouldSetDefaultDrawerQuantityWhenNoDrawerRequest() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest()).isNotNull();
            assertThat(result.getDrawerRequest().getDrawerQuantity()).isEqualTo(3);
        }

        @Test
        @DisplayName("Should set default drawer model to ANTARO when no drawer request")
        void shouldSetDefaultDrawerModelWhenNoDrawerRequest() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest().getDrawerModel())
                    .isEqualTo(DrawerModelEnum.ANTARO_TANDEMBOX);
        }

        @Test
        @DisplayName("Should preserve existing drawer quantity when specified")
        void shouldPreserveExistingDrawerQuantity() {
            CabinetRequest request = createInputRequestWithDrawer(850, 5, DrawerModelEnum.SEVROLL_BALL);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest().getDrawerQuantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("Should preserve existing drawer model when specified")
        void shouldPreserveExistingDrawerModel() {
            CabinetRequest request = createInputRequestWithDrawer(850, 4, DrawerModelEnum.SEVROLL_BALL);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest().getDrawerModel())
                    .isEqualTo(DrawerModelEnum.SEVROLL_BALL);
        }

        @Test
        @DisplayName("Should preserve drawer base HDF setting")
        void shouldPreserveDrawerBaseHdf() {
            CabinetRequest request = createInputRequestWithDrawer(850, 3, DrawerModelEnum.ANTARO_TANDEMBOX);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest().isDrawerBaseHdf()).isTrue();
        }

        @Test
        @DisplayName("Should set drawer front details to null (equal height drawers)")
        void shouldSetDrawerFrontDetailsToNull() {
            CabinetRequest request = createInputRequest(850);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest().getDrawerFrontDetails()).isNull();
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
            request.setWidth(500);
            request.setDepth(540);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getWidth()).isEqualTo(500);
            assertThat(result.getDepth()).isEqualTo(540);
        }
    }
}
