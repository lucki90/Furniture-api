package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

@DisplayName("BaseOneDoorKitchenCabinetPreparer Tests")
class BaseOneDoorKitchenCabinetPreparerTest {

    private BaseOneDoorKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new BaseOneDoorKitchenCabinetPreparer();
    }

    private CabinetRequest createInputRequest(int height) {
        return CabinetRequest.builder()
                .width(400)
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
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.STANDARD);
        }

        @Test
        @DisplayName("Should set front type to ONE_DOOR")
        void shouldSetFrontTypeToOneDoor() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        }

        @Test
        @DisplayName("Should preserve inset front mounting")
        void shouldPreserveInsetFrontMounting() {
            CabinetRequest request = createInputRequest(720);
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontMountingType()).isEqualTo(FrontMountingTypeEnum.INSET);
        }

        @Test
        @DisplayName("Should combine bottom wreath on floor with inset front mounting")
        void shouldCombineBottomWreathOnFloorWithInsetFrontMounting() {
            CabinetRequest request = createInputRequest(720);
            request.setBottomWreathOnFloor(true);
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.BOTTOM_ON_FLOOR);
            assertThat(result.getFrontMountingType()).isEqualTo(FrontMountingTypeEnum.INSET);
        }
    }

    @Nested
    @DisplayName("Base cabinet settings")
    class BaseCabinetSettingsTests {

        @Test
        @DisplayName("Should set covered with counter top to true")
        void shouldSetCoveredWithCounterTopTrue() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isCoveredWithCounterTop()).isTrue();
        }

        @Test
        @DisplayName("Should set hanging to false (base cabinet)")
        void shouldSetHangingFalse() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isHanging()).isFalse();
        }

        @Test
        @DisplayName("Should set hanging on rail to false")
        void shouldSetHangingOnRailFalse() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isHangingOnRail()).isFalse();
        }

        @Test
        @DisplayName("Should set standing on feet to true")
        void shouldSetStandingOnFeetTrue() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isStandingOnFeet()).isTrue();
        }

        @Test
        @DisplayName("Should set need backs to true")
        void shouldSetNeedBacksTrue() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isNeedBacks()).isTrue();
        }

        @Test
        @DisplayName("Should set back in groove to false")
        void shouldSetBackInGrooveFalse() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isBackInGroove()).isFalse();
        }

        @Test
        @DisplayName("Should set front extended to false")
        void shouldSetFrontExtendedFalse() {
            CabinetRequest request = createInputRequest(720);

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
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest()).isNotNull();
            assertThat(result.getDrawerRequest().getDrawerQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set drawer model to null")
        void shouldSetDrawerModelToNull() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest().getDrawerModel()).isNull();
        }

        @Test
        @DisplayName("Should set drawer base HDF to false")
        void shouldSetDrawerBaseHdfFalse() {
            CabinetRequest request = createInputRequest(720);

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
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getBoxMaterial())
                    .isEqualTo(MaterialCode.BOARD_CHIPBOARD);
        }

        @Test
        @DisplayName("Should set box board thickness to 18mm")
        void shouldSetBoxBoardThickness18() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getBoxBoardThickness()).isEqualTo(18);
        }

        @Test
        @DisplayName("Should set front board thickness to 18mm")
        void shouldSetFrontBoardThickness18() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getFrontBoardThickness()).isEqualTo(18);
        }
    }

    @Nested
    @DisplayName("Height adjustment")
    class HeightAdjustmentTests {

        @ParameterizedTest
        @ValueSource(ints = {680, 720, 760})
        @DisplayName("Should not modify corpus height for valid heights")
        void shouldNotModifyCorpusHeight(int height) {
            CabinetRequest request = createInputRequest(height);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getHeight()).isEqualTo(height);
        }
    }

    @Nested
    @DisplayName("Return value")
    class ReturnValueTests {

        @Test
        @DisplayName("Should return the same request object (mutated)")
        void shouldReturnSameRequestObject() {
            CabinetRequest request = createInputRequest(720);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result).isSameAs(request);
        }

        @Test
        @DisplayName("Should preserve original width and depth")
        void shouldPreserveOriginalWidthAndDepth() {
            CabinetRequest request = createInputRequest(720);
            request.setWidth(500);
            request.setDepth(540);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getWidth()).isEqualTo(500);
            assertThat(result.getDepth()).isEqualTo(540);
        }

        @Test
        @DisplayName("Should preserve original shelf quantity")
        void shouldPreserveOriginalShelfQuantity() {
            CabinetRequest request = createInputRequest(720);
            request.setShelfQuantity(3);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isEqualTo(3);
        }
    }
}
