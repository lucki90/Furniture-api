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
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrainerFrontTypeEnum;

@DisplayName("UpperDrainerKitchenCabinetPreparer Tests")
class UpperDrainerKitchenCabinetPreparerTest {

    private UpperDrainerKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new UpperDrainerKitchenCabinetPreparer();
    }

    private CabinetRequest createRequest(DrainerFrontTypeEnum drainerFrontType) {
        return CabinetRequest.builder()
                .width(600)
                .height(720)
                .depth(300)
                .drainerFrontType(drainerFrontType)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Cabinet type configuration")
    class CabinetTypeConfigTests {

        @Test
        @DisplayName("Should set cabinet type to DRAINER")
        void shouldSetCabinetTypeToDrainer() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.OPEN));

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.DRAINER);
        }

        @Test
        @DisplayName("Should not set covered with counter top (hanging cabinet)")
        void shouldNotSetCoveredWithCounterTop() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.OPEN));

            assertThat(result.isCoveredWithCounterTop()).isFalse();
        }

        @Test
        @DisplayName("Should set hanging to true (wall-mounted cabinet)")
        void shouldSetHangingTrue() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.OPEN));

            assertThat(result.isHanging()).isTrue();
        }

        @Test
        @DisplayName("Should set hanging on rail to true")
        void shouldSetHangingOnRailTrue() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.OPEN));

            assertThat(result.isHangingOnRail()).isTrue();
        }

        @Test
        @DisplayName("Should set standing on feet to false (hanging cabinet)")
        void shouldSetStandingOnFeetFalse() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.OPEN));

            assertThat(result.isStandingOnFeet()).isFalse();
        }
    }

    @Nested
    @DisplayName("Front type resolution")
    class FrontTypeTests {

        @Test
        @DisplayName("Should set front type to OPEN when drainerFrontType is null")
        void shouldDefaultToOpenWhenNull() {
            CabinetRequest result = preparer.prepare(createRequest(null));

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.OPEN);
        }

        @Test
        @DisplayName("Should set front type to OPEN for DrainerFrontTypeEnum.OPEN")
        void shouldSetOpenFrontTypeForOpen() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.OPEN));

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.OPEN);
        }

        @Test
        @DisplayName("Should set front type to ONE_DOOR for DrainerFrontTypeEnum.ONE_DOOR")
        void shouldSetOneDoorFrontTypeForOneDoor() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.ONE_DOOR));

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        }

        @Test
        @DisplayName("Should set front type to TWO_DOORS for DrainerFrontTypeEnum.TWO_DOORS")
        void shouldSetTwoDoorsFrontTypeForTwoDoors() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.TWO_DOORS));

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.TWO_DOORS);
        }
    }

    @Nested
    @DisplayName("Additional preparations")
    class AdditionalPreparationsTests {

        @Test
        @DisplayName("Should set shelf quantity to 0 (drainer tray occupies interior)")
        void shouldSetShelfQuantityToZero() {
            CabinetRequest request = createRequest(DrainerFrontTypeEnum.OPEN);
            request.setShelfQuantity(2);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isZero();
        }
    }

    @Nested
    @DisplayName("Material configuration")
    class MaterialConfigTests {

        @Test
        @DisplayName("Should set box material to CHIPBOARD")
        void shouldSetBoxMaterialToChipboard() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.OPEN));

            assertThat(result.getMaterialRequest().getBoxMaterial())
                    .isEqualTo(MaterialCode.BOARD_CHIPBOARD);
        }

        @Test
        @DisplayName("Should set box board thickness to 18mm")
        void shouldSetBoxBoardThickness18() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.OPEN));

            assertThat(result.getMaterialRequest().getBoxBoardThickness()).isEqualTo(18);
        }

        @Test
        @DisplayName("Should set front board thickness to 18mm")
        void shouldSetFrontBoardThickness18() {
            CabinetRequest result = preparer.prepare(createRequest(DrainerFrontTypeEnum.OPEN));

            assertThat(result.getMaterialRequest().getFrontBoardThickness()).isEqualTo(18);
        }
    }

    @Nested
    @DisplayName("Return value")
    class ReturnValueTests {

        @Test
        @DisplayName("Should return the same request object (mutated)")
        void shouldReturnSameRequestObject() {
            CabinetRequest request = createRequest(DrainerFrontTypeEnum.OPEN);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result).isSameAs(request);
        }

        @Test
        @DisplayName("Should preserve original dimensions")
        void shouldPreserveOriginalDimensions() {
            CabinetRequest request = createRequest(DrainerFrontTypeEnum.OPEN);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getWidth()).isEqualTo(600);
            assertThat(result.getHeight()).isEqualTo(720);
            assertThat(result.getDepth()).isEqualTo(300);
        }
    }
}
