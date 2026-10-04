package pl.lucki.furniture_api.kitchen.domain.preset;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

@DisplayName("CabinetPresetConfigurationSanitizer")
class CabinetPresetConfigurationSanitizerTest {

    @Test
    @DisplayName("P2: bez pozycji, materiałów, nazwy i identyfikatora; konfiguracja szafki zostaje")
    void stripsPlacementAndMaterials() {
        ProjectCabinetRequest preset = CabinetPresetConfigurationSanitizer.strip(
                CabinetPresetFixtures.placedDrawerCabinet());

        assertThat(preset.getCabinetId()).isNull();
        assertThat(preset.getName()).isNull();
        assertThat(preset.getPositionX()).isZero();
        assertThat(preset.getPositionY()).isZero();
        assertThat(preset.getPositioningMode()).isNull();
        assertThat(preset.getGapFromCountertopMm()).isNull();
        assertThat(preset.getGapFromAnchorMm()).isNull();
        assertThat(preset.getGapBeforeMm()).isNull();
        assertThat(preset.getCabinetSide()).isNull();
        assertThat(preset.getMaterialRequest()).isNull();
        assertThat(preset.getMaterialPresetCode()).isNull();
        assertThat(preset.isVarnishedFront()).isFalse();

        assertThat(preset.getKitchenCabinetType()).isEqualTo(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS);
        assertThat(preset.getWidth()).isEqualTo(800);
        assertThat(preset.getDrawerLayoutType()).isEqualTo(DrawerLayoutTypeEnum.EQUAL);
        assertThat(preset.getDrawerRequest().getDrawerQuantity()).isEqualTo(4);
        assertThat(preset.getBlockUpperAbove()).isTrue();
    }
}
