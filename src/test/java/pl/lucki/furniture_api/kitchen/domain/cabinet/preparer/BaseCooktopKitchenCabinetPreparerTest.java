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
import pl.lucki.furniture_api.kitchen.domain.cabinet.CooktopFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CooktopTypeEnum;

@DisplayName("BaseCooktopKitchenCabinetPreparer Tests")
class BaseCooktopKitchenCabinetPreparerTest {

    private BaseCooktopKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new BaseCooktopKitchenCabinetPreparer();
    }

    private CabinetRequest createInputRequest() {
        return CabinetRequest.builder()
                .width(600)
                .height(720)
                .depth(530)
                .shelfQuantity(1)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Cabinet type configuration")
    class CabinetTypeTests {

        @Test
        @DisplayName("Should set COOKTOP_GAS for GAS cooktop type")
        void shouldSetGasType() {
            CabinetRequest req = createInputRequest();
            req.setCooktopType(CooktopTypeEnum.GAS);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.COOKTOP_GAS);
        }

        @Test
        @DisplayName("Should set COOKTOP_INDUCTION for INDUCTION cooktop type")
        void shouldSetInductionType() {
            CabinetRequest req = createInputRequest();
            req.setCooktopType(CooktopTypeEnum.INDUCTION);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.COOKTOP_INDUCTION);
        }

        @Test
        @DisplayName("Should set COOKTOP_INDUCTION when cooktopType is null (default)")
        void shouldSetInductionWhenTypeIsNull() {
            CabinetRequest req = createInputRequest();
            req.setCooktopType(null);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.COOKTOP_INDUCTION);
        }
    }

    @Nested
    @DisplayName("NeedBacks (HDF back panel)")
    class NeedBacksTests {

        @Test
        @DisplayName("Should set needBacks=false for GAS (ventilation required)")
        void shouldSetNeedBacksFalseForGas() {
            CabinetRequest req = createInputRequest();
            req.setCooktopType(CooktopTypeEnum.GAS);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.isNeedBacks()).isFalse();
        }

        @Test
        @DisplayName("Should set needBacks=true for INDUCTION")
        void shouldSetNeedBacksTrueForInduction() {
            CabinetRequest req = createInputRequest();
            req.setCooktopType(CooktopTypeEnum.INDUCTION);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.isNeedBacks()).isTrue();
        }
    }

    @Nested
    @DisplayName("Front type mapping")
    class FrontTypeMappingTests {

        @Test
        @DisplayName("Should set DRAWER front type for DRAWERS cooktop front")
        void shouldSetDrawerFrontForDrawers() {
            CabinetRequest req = createInputRequest();
            req.setCooktopFrontType(CooktopFrontTypeEnum.DRAWERS);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.DRAWER);
        }

        @Test
        @DisplayName("Should set TWO_DOORS front type for TWO_DOORS cooktop front")
        void shouldSetTwoDoorsFrontForTwoDoors() {
            CabinetRequest req = createInputRequest();
            req.setCooktopFrontType(CooktopFrontTypeEnum.TWO_DOORS);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.TWO_DOORS);
        }

        @Test
        @DisplayName("Should set ONE_DOOR front type for ONE_DOOR cooktop front")
        void shouldSetOneDoorFront() {
            CabinetRequest req = createInputRequest();
            req.setCooktopFrontType(CooktopFrontTypeEnum.ONE_DOOR);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        }

        @Test
        @DisplayName("Should default to DRAWER when cooktopFrontType is null")
        void shouldDefaultToDrawerWhenNull() {
            CabinetRequest req = createInputRequest();
            req.setCooktopFrontType(null);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.DRAWER);
        }
    }

    @Nested
    @DisplayName("Drawer configuration")
    class DrawerConfigTests {

        @Test
        @DisplayName("Should set default 3 drawers for DRAWERS type when none provided")
        void shouldSetThreeDrawersAsDefault() {
            CabinetRequest req = createInputRequest();
            req.setCooktopFrontType(CooktopFrontTypeEnum.DRAWERS);
            req.setDrawerRequest(null);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getDrawerRequest().getDrawerQuantity()).isEqualTo(3);
        }

        @Test
        @DisplayName("Should set shelfQuantity=0 for DRAWERS type")
        void shouldSetZeroShelvesForDrawers() {
            CabinetRequest req = createInputRequest();
            req.setCooktopFrontType(CooktopFrontTypeEnum.DRAWERS);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("Should keep shelfQuantity for non-DRAWERS types")
        void shouldKeepShelvesForNonDrawers() {
            CabinetRequest req = createInputRequest();
            req.setShelfQuantity(1);
            req.setCooktopFrontType(CooktopFrontTypeEnum.TWO_DOORS);

            CabinetRequest result = preparer.prepare(req);

            assertThat(result.getShelfQuantity()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Common corpus settings")
    class CorpusSettingsTests {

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
    }
}
