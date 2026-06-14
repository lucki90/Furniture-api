package pl.lucki.furniture_api.kitchen.domain.cabinet;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Testy kontraktu {@link LiftMechanismTypeEnum} — wymóg klasycznych zawiasów per mechanizm
 * oraz mechanizm domyślny dla legacy szafek bez jawnego podnośnika.
 */
class LiftMechanismTypeEnumTest {

    @Test
    void onlyGasGtvRequiresClassicHinges() {
        assertThat(LiftMechanismTypeEnum.GAS_GTV.requiresClassicHinges()).isTrue();
    }

    @Test
    void aventosSystemsAreFrontMountedAndDoNotRequireClassicHinges() {
        assertThat(LiftMechanismTypeEnum.AVENTOS_HK_TOP.requiresClassicHinges()).isFalse();
        assertThat(LiftMechanismTypeEnum.AVENTOS_HK_S.requiresClassicHinges()).isFalse();
        assertThat(LiftMechanismTypeEnum.AVENTOS_HF_TOP.requiresClassicHinges()).isFalse();
    }

    @Test
    void onlyHkSSupportsIntegratedTipOnSku() {
        assertThat(LiftMechanismTypeEnum.AVENTOS_HK_S.supportsIntegratedTipOn()).isTrue();
        assertThat(LiftMechanismTypeEnum.GAS_GTV.supportsIntegratedTipOn()).isFalse();
        assertThat(LiftMechanismTypeEnum.AVENTOS_HK_TOP.supportsIntegratedTipOn()).isFalse();
        assertThat(LiftMechanismTypeEnum.AVENTOS_HF_TOP.supportsIntegratedTipOn()).isFalse();
    }

    @Test
    void defaultMechanismIsGasGtvForLegacyCompatibility() {
        assertThat(LiftMechanismTypeEnum.defaultMechanism()).isEqualTo(LiftMechanismTypeEnum.GAS_GTV);
    }
}
