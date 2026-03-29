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

@DisplayName("BaseDishwasherKitchenCabinetPreparer Tests")
class BaseDishwasherKitchenCabinetPreparerTest {

    private BaseDishwasherKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new BaseDishwasherKitchenCabinetPreparer();
    }

    private CabinetRequest createInputRequest() {
        return CabinetRequest.builder()
                .width(600)
                .height(720)
                .depth(570)
                .shelfQuantity(0)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Cabinet type configuration")
    class CabinetTypeTests {

        @Test
        @DisplayName("Should set cabinetType to DISHWASHER")
        void shouldSetDishwasherType() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.DISHWASHER);
        }

        @Test
        @DisplayName("Should set frontType to ONE_DOOR")
        void shouldSetOneDoorFront() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        }
    }

    @Nested
    @DisplayName("Zero-corpus settings (no sides/wreaths)")
    class ZeroCorpusTests {

        @Test
        @DisplayName("Should set needBacks=false (no HDF back panel)")
        void shouldSetNeedBacksFalse() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.isNeedBacks()).isFalse();
        }

        @Test
        @DisplayName("Should set shelfQuantity=0")
        void shouldSetZeroShelves() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set drawerQuantity=0")
        void shouldSetZeroDrawers() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.getDrawerRequest()).isNotNull();
            assertThat(result.getDrawerRequest().getDrawerQuantity()).isZero();
        }
    }

    @Nested
    @DisplayName("Hanging and feet settings")
    class HangingAndFeetTests {

        @Test
        @DisplayName("Should set standingOnFeet=false (dishwasher manages its own height)")
        void shouldSetNotStandingOnFeet() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.isStandingOnFeet()).isFalse();
        }

        @Test
        @DisplayName("Should set isHanging=false")
        void shouldSetNotHanging() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.isHanging()).isFalse();
        }

        @Test
        @DisplayName("Should set coveredWithCounterTop=true")
        void shouldSetCoveredWithCounterTop() {
            CabinetRequest result = preparer.prepare(createInputRequest());
            assertThat(result.isCoveredWithCounterTop()).isTrue();
        }
    }
}
