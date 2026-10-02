package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;

@DisplayName("BaseOvenKitchenCabinetPreparer Tests")
class BaseOvenKitchenCabinetPreparerTest {

    private BaseOvenKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new BaseOvenKitchenCabinetPreparer();
    }

    private CabinetRequest createInputRequest() {
        return CabinetRequest.builder()
                .width(600)
                .height(820)
                .depth(550)
                .shelfQuantity(0)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Cabinet type configuration")
    class CabinetTypeTests {

        @Test
        @DisplayName("Should set cabinetType to BASE_OVEN")
        void shouldSetBaseOvenType() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.BASE_OVEN);
        }
    }

    @Nested
    @DisplayName("Front type mapping by lower section")
    class FrontTypeMappingTests {

        @Test
        @DisplayName("Should set ONE_DOOR for HINGED_DOOR lower section")
        void shouldSetOneDoorForHingedDoor() {
            CabinetRequest req = createInputRequest();
            req.setOvenLowerSectionType(OvenLowerSectionTypeEnum.HINGED_DOOR);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        }

        @Test
        @DisplayName("Should set OPEN for LOW_DRAWER lower section")
        void shouldSetOpenForLowDrawer() {
            CabinetRequest req = createInputRequest();
            req.setOvenLowerSectionType(OvenLowerSectionTypeEnum.LOW_DRAWER);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.OPEN);
        }

        @Test
        @DisplayName("Should set OPEN for NONE lower section")
        void shouldSetOpenForNone() {
            CabinetRequest req = createInputRequest();
            req.setOvenLowerSectionType(OvenLowerSectionTypeEnum.NONE);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.OPEN);
        }

        @Test
        @DisplayName("Should set OPEN when lowerSection is null")
        void shouldSetOpenWhenLowerSectionIsNull() {
            CabinetRequest req = createInputRequest();
            req.setOvenLowerSectionType(null);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.OPEN);
        }
    }

    @Nested
    @DisplayName("Drawer request for LOW_DRAWER")
    class DrawerRequestTests {

        @Test
        @DisplayName("Should preserve drawer model for LOW_DRAWER section")
        void shouldPreserveDrawerModelForLowDrawer() {
            CabinetRequest req = createInputRequest();
            req.setOvenLowerSectionType(OvenLowerSectionTypeEnum.LOW_DRAWER);
            req.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(1)
                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                    .build());

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getDrawerRequest().getDrawerModel()).isEqualTo(DrawerModelEnum.ANTARO_TANDEMBOX);
            assertThat(result.getDrawerRequest().getDrawerQuantity()).isZero();
        }

        @Test
        @DisplayName("Should reset drawer request for HINGED_DOOR section")
        void shouldResetDrawerForHingedDoor() {
            CabinetRequest req = createInputRequest();
            req.setOvenLowerSectionType(OvenLowerSectionTypeEnum.HINGED_DOOR);
            req.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(1)
                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                    .build());

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getDrawerRequest().getDrawerModel()).isNull();
            assertThat(result.getDrawerRequest().getDrawerQuantity()).isZero();
        }
    }

    @Nested
    @DisplayName("Common corpus settings")
    class CorpusSettingsTests {

        @ParameterizedTest
        @ValueSource(booleans = {false, true})
        @DisplayName("Should normalize coveredWithCounterTop=true for a built-in oven cabinet")
        void shouldSetCoveredWithCounterTop(boolean incomingCoveredWithCounterTop) {
            CabinetRequest request = createInputRequest();
            request.setCoveredWithCounterTop(incomingCoveredWithCounterTop);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isCoveredWithCounterTop()).isTrue();
        }

        @Test
        @DisplayName("Should set needBacks=true")
        void shouldSetNeedBacks() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.isNeedBacks()).isTrue();
        }

        @Test
        @DisplayName("Should set shelfQuantity=0")
        void shouldSetZeroShelves() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set standingOnFeet=false")
        void shouldSetNotStandingOnFeet() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.isStandingOnFeet()).isFalse();
        }
    }
}
