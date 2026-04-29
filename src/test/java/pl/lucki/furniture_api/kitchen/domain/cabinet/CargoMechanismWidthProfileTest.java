package pl.lucki.furniture_api.kitchen.domain.cabinet;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CargoMechanismWidthProfileTest {

    @Test
    void shouldRecognizeNominalWidths() {
        assertThat(CargoMechanismWidthProfile.isNominalWidth(150)).isTrue();
        assertThat(CargoMechanismWidthProfile.isNominalWidth(200)).isTrue();
        assertThat(CargoMechanismWidthProfile.isNominalWidth(600)).isTrue();
        assertThat(CargoMechanismWidthProfile.isNominalWidth(250)).isFalse();
    }

    @Test
    void shouldPickNearestNominalWidthWithinSupportedRange() {
        assertThat(CargoMechanismWidthProfile.pickForWidth(150)).isEqualTo(CargoMechanismWidthProfile.WIDTH_150);
        assertThat(CargoMechanismWidthProfile.pickForWidth(199)).isEqualTo(CargoMechanismWidthProfile.WIDTH_150);
        assertThat(CargoMechanismWidthProfile.pickForWidth(250)).isEqualTo(CargoMechanismWidthProfile.WIDTH_200);
        assertThat(CargoMechanismWidthProfile.pickForWidth(399)).isEqualTo(CargoMechanismWidthProfile.WIDTH_300);
        assertThat(CargoMechanismWidthProfile.pickForWidth(600)).isEqualTo(CargoMechanismWidthProfile.WIDTH_600);
    }

    @Test
    void shouldClampOutsideRangeToFirstOrLastProfile() {
        assertThat(CargoMechanismWidthProfile.pickForWidth(120)).isEqualTo(CargoMechanismWidthProfile.WIDTH_150);
        assertThat(CargoMechanismWidthProfile.pickForWidth(650)).isEqualTo(CargoMechanismWidthProfile.WIDTH_600);
    }

    @Test
    void shouldBuildModelCodeFromBrandNominalWidthAndDrawerQuantity() {
        assertThat(CargoMechanismWidthProfile.WIDTH_300.toModelCode(CargoBrandEnum.GTV, 2))
                .isEqualTo("GTV_300_2");
    }
}
