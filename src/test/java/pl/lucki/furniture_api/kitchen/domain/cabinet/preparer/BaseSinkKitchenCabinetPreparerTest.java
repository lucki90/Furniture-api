package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.SinkFrontTypeEnum;

@DisplayName("BaseSinkKitchenCabinetPreparer Tests")
class BaseSinkKitchenCabinetPreparerTest {

    private BaseSinkKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new BaseSinkKitchenCabinetPreparer();
    }

    private CabinetRequest createInputRequest() {
        return CabinetRequest.builder()
                .width(600)
                .height(720)
                .depth(530)
                .shelfQuantity(2)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Corpus type configuration")
    class CorpusTypeTests {

        @Test
        @DisplayName("Should set cabinetType to SINK when not bottomWreathOnFloor")
        void shouldSetSinkType() {
            CabinetRequest req = createInputRequest();

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.SINK);
        }

        @Test
        @DisplayName("Should set cabinetType to SINK_ON_FLOOR when bottomWreathOnFloor=true")
        void shouldSetSinkOnFloorType() {
            CabinetRequest req = createInputRequest();
            req.setBottomWreathOnFloor(true);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.SINK_ON_FLOOR);
        }
    }

    @Nested
    @DisplayName("Cabinet settings")
    class CabinetSettingsTests {

        @Test
        @DisplayName("Should set coveredWithCounterTop=true")
        void shouldSetCoveredWithCounterTop() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.isCoveredWithCounterTop()).isTrue();
        }

        @Test
        @DisplayName("Should set standingOnFeet=true")
        void shouldSetStandingOnFeet() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.isStandingOnFeet()).isTrue();
        }

        @Test
        @DisplayName("Should set isHanging=false")
        void shouldSetNotHanging() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.isHanging()).isFalse();
        }

        @Test
        @DisplayName("Should set shelfQuantity to 0")
        void shouldSetShelfQuantityToZero() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set needBacks=true")
        void shouldSetNeedBacks() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.isNeedBacks()).isTrue();
        }
    }

    @Nested
    @DisplayName("Front type mapping without apron")
    class FrontTypeMappingWithoutApronTests {

        @Test
        @DisplayName("Should map ONE_DOOR → ONE_DOOR when apron disabled")
        void shouldMapOneDoorWithoutApron() {
            CabinetRequest req = createInputRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.ONE_DOOR);
            req.setSinkApronEnabled(false);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        }

        @Test
        @DisplayName("Should map TWO_DOORS → TWO_DOORS when apron disabled")
        void shouldMapTwoDoorsWithoutApron() {
            CabinetRequest req = createInputRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.TWO_DOORS);
            req.setSinkApronEnabled(false);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.TWO_DOORS);
        }

        @Test
        @DisplayName("Should map DRAWER → DRAWER when apron disabled")
        void shouldMapDrawerWithoutApron() {
            CabinetRequest req = createInputRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.DRAWER);
            req.setSinkApronEnabled(false);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.DRAWER);
        }
    }

    @Nested
    @DisplayName("Front type mapping with apron")
    class FrontTypeMappingWithApronTests {

        @Test
        @DisplayName("Should map ONE_DOOR → SINK_ONE_DOOR when apron enabled")
        void shouldMapOneDoorWithApron() {
            CabinetRequest req = createInputRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.ONE_DOOR);
            req.setSinkApronEnabled(true);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.SINK_ONE_DOOR);
        }

        @Test
        @DisplayName("Should map TWO_DOORS → SINK_TWO_DOORS when apron enabled")
        void shouldMapTwoDoorsWithApron() {
            CabinetRequest req = createInputRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.TWO_DOORS);
            req.setSinkApronEnabled(true);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.SINK_TWO_DOORS);
        }

        @Test
        @DisplayName("Should map DRAWER → SINK_DRAWER when apron enabled")
        void shouldMapDrawerWithApron() {
            CabinetRequest req = createInputRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.DRAWER);
            req.setSinkApronEnabled(true);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.SINK_DRAWER);
        }

        @Test
        @DisplayName("Should use SINK_TWO_DOORS when sinkFrontType is null and apron enabled")
        void shouldUseSinkTwoDoorsWhenNullWithApron() {
            CabinetRequest req = createInputRequest();
            req.setSinkFrontType(null);
            req.setSinkApronEnabled(true);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.SINK_TWO_DOORS);
        }
    }

    @Nested
    @DisplayName("Drawer request configuration")
    class DrawerRequestTests {

        @Test
        @DisplayName("Should set drawerQuantity=0 for non-DRAWER front type")
        void shouldSetZeroDrawersForNonDrawerType() {
            CabinetRequest req = createInputRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.ONE_DOOR);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getDrawerRequest()).isNotNull();
            assertThat(result.getDrawerRequest().getDrawerQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set default drawerQuantity=1 for DRAWER type when no drawer request")
        void shouldSetDefaultOneDrawerForDrawerType() {
            CabinetRequest req = createInputRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.DRAWER);
            req.setDrawerRequest(null);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getDrawerRequest()).isNotNull();
            assertThat(result.getDrawerRequest().getDrawerQuantity()).isEqualTo(1);
        }

        @Test
        @DisplayName("Should preserve existing drawerRequest for DRAWER type")
        void shouldPreserveExistingDrawerRequest() {
            CabinetRequest req = createInputRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.DRAWER);
            req.setDrawerRequest(DrawerRequest.builder().drawerQuantity(2).build());

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getDrawerRequest().getDrawerQuantity()).isEqualTo(2);
        }
    }
}
