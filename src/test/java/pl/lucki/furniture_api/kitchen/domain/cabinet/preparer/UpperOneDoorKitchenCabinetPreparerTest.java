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

@DisplayName("UpperOneDoorKitchenCabinetPreparer Tests")
class UpperOneDoorKitchenCabinetPreparerTest {

    private UpperOneDoorKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new UpperOneDoorKitchenCabinetPreparer();
    }

    private CabinetRequest createInputRequest(boolean liftUp) {
        return CabinetRequest.builder()
                .width(400)
                .height(720)
                .depth(300)
                .shelfQuantity(1)
                .liftUp(liftUp)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Cabinet type configuration")
    class CabinetTypeTests {

        @Test
        @DisplayName("Should set cabinetType to STANDARD")
        void shouldSetStandardType() {
            CabinetRequest result = preparer.prepare(createInputRequest(false));
            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.STANDARD);
        }
    }

    @Nested
    @DisplayName("Front type based on liftUp flag")
    class FrontTypeTests {

        @Test
        @DisplayName("Should set ONE_DOOR front when liftUp=false")
        void shouldSetOneDoorWhenNotLiftUp() {
            CabinetRequest result = preparer.prepare(createInputRequest(false));
            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        }

        @Test
        @DisplayName("Should set UPWARDS front when liftUp=true")
        void shouldSetUpwardsFrontWhenLiftUp() {
            CabinetRequest result = preparer.prepare(createInputRequest(true));
            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.UPWARDS);
        }
    }

    @Nested
    @DisplayName("Hanging settings")
    class HangingSettingsTests {

        @Test
        @DisplayName("Should set isHanging=true")
        void shouldSetHanging() {
            CabinetRequest result = preparer.prepare(createInputRequest(false));
            assertThat(result.isHanging()).isTrue();
        }

        @Test
        @DisplayName("Should set isHangingOnRail=true")
        void shouldSetHangingOnRail() {
            CabinetRequest result = preparer.prepare(createInputRequest(false));
            assertThat(result.isHangingOnRail()).isTrue();
        }

        @Test
        @DisplayName("Should set coveredWithCounterTop=false (hanging cabinet has no countertop)")
        void shouldSetNotCoveredWithCounterTop() {
            CabinetRequest result = preparer.prepare(createInputRequest(false));
            assertThat(result.isCoveredWithCounterTop()).isFalse();
        }

        @Test
        @DisplayName("Should set standingOnFeet=false")
        void shouldSetNotStandingOnFeet() {
            CabinetRequest result = preparer.prepare(createInputRequest(false));
            assertThat(result.isStandingOnFeet()).isFalse();
        }
    }
}
