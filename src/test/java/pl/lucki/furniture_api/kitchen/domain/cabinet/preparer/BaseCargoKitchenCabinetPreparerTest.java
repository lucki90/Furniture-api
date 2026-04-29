package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoBrandEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoVariantEnum;

@DisplayName("BaseCargoKitchenCabinetPreparer Tests")
class BaseCargoKitchenCabinetPreparerTest {

    private BaseCargoKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new BaseCargoKitchenCabinetPreparer();
    }

    @Test
    void shouldPrepareMechanismVariantAsCargoWithSingleDoorAndNoShelves() {
        CabinetRequest request = CabinetRequest.builder()
                .width(300)
                .height(720)
                .depth(560)
                .shelfQuantity(3)
                .cargoVariant(CargoVariantEnum.MECHANISM)
                .materialRequest(MaterialRequest.builder().build())
                .build();

        CabinetRequest result = preparer.prepare(request);

        assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.CARGO);
        assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        assertThat(result.getShelfQuantity()).isZero();
        assertThat(result.getDrawerRequest()).isNotNull();
        assertThat(result.getDrawerRequest().getDrawerQuantity()).isEqualTo(3);
        assertThat(result.getDrawerRequest().getDrawerModel()).isNull();
        assertThat(result.getCargoBrand()).isEqualTo(CargoBrandEnum.BLUM);
        assertThat(result.isCoveredWithCounterTop()).isTrue();
        assertThat(result.isStandingOnFeet()).isTrue();
    }

    @Test
    void shouldPrepareDrawersVariantWithCargoDrawerFrontAndDefaultDrawerConfig() {
        CabinetRequest request = CabinetRequest.builder()
                .width(300)
                .height(720)
                .depth(560)
                .cargoVariant(CargoVariantEnum.DRAWERS)
                .materialRequest(MaterialRequest.builder().build())
                .build();

        CabinetRequest result = preparer.prepare(request);

        assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.CARGO);
        assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.CARGO_DRAWERS);
        assertThat(result.getDrawerRequest()).isNotNull();
        assertThat(result.getDrawerRequest().getDrawerQuantity()).isEqualTo(3);
        assertThat(result.getDrawerRequest().getDrawerModel()).isEqualTo(DrawerModelEnum.ANTARO_TANDEMBOX);
    }

    @Test
    void shouldPreserveExistingDrawerQuantityAndModelForDrawersVariant() {
        CabinetRequest request = CabinetRequest.builder()
                .width(400)
                .height(780)
                .depth(560)
                .cargoVariant(CargoVariantEnum.DRAWERS)
                .materialRequest(MaterialRequest.builder().build())
                .drawerRequest(DrawerRequest.builder()
                        .drawerQuantity(2)
                        .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                        .drawerBaseHdf(true)
                        .build())
                .build();

        CabinetRequest result = preparer.prepare(request);

        assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.CARGO_DRAWERS);
        assertThat(result.getDrawerRequest().getDrawerQuantity()).isEqualTo(2);
        assertThat(result.getDrawerRequest().getDrawerModel()).isEqualTo(DrawerModelEnum.ANTARO_TANDEMBOX);
        assertThat(result.getDrawerRequest().isDrawerBaseHdf()).isTrue();
    }
}
