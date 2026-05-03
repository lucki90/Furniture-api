package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;

@DisplayName("PantryPassageKitchenCabinetPreparer Tests")
class PantryPassageKitchenCabinetPreparerTest {

    private PantryPassageKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new PantryPassageKitchenCabinetPreparer();
    }

    @Test
    void shouldPreparePantryPassageAsTwoDoorFrameWithoutBacksOrFeet() {
        CabinetRequest request = CabinetRequest.builder()
                .width(900)
                .height(2200)
                .depth(120)
                .shelfQuantity(3)
                .materialRequest(MaterialRequest.builder()
                        .frontMaterial("MDF")
                        .frontColor("WHITE")
                        .frontVeneerColor("WHITE")
                        .frontBoardThickness(19)
                        .build())
                .build();

        CabinetRequest result = preparer.prepare(request);

        assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.PANTRY_PASSAGE);
        assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.TWO_DOORS);
        assertThat(result.getShelfQuantity()).isZero();
        assertThat(result.isNeedBacks()).isFalse();
        assertThat(result.isStandingOnFeet()).isFalse();
        assertThat(result.isCoveredWithCounterTop()).isFalse();
        assertThat(result.getMaterialRequest().getBoxMaterial()).isEqualTo("MDF");
        assertThat(result.getMaterialRequest().getBoxColor()).isEqualTo("WHITE");
        assertThat(result.getMaterialRequest().getBoxBoardThickness()).isEqualTo(19);
    }

    @Test
    void shouldPreserveOneDoorVariantForNarrowPantryPassage() {
        CabinetRequest request = CabinetRequest.builder()
                .width(550)
                .height(2200)
                .depth(120)
                .frontType(FrontTypeEnum.ONE_DOOR)
                .materialRequest(MaterialRequest.builder()
                        .frontMaterial("MDF")
                        .frontBoardThickness(18)
                        .build())
                .build();

        CabinetRequest result = preparer.prepare(request);

        assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
    }
}
