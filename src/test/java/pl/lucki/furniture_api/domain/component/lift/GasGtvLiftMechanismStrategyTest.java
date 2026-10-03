package pl.lucki.furniture_api.domain.component.lift;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.component.gasLift.LiftComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Testy strategii podnośnika gazowego GTV ({@link GasGtvLiftMechanismStrategy}).
 *
 * <p>Strategia jest cienkim adapterem na {@link GasLiftCalculator} — sprawdzamy delegację doboru,
 * typ mechanizmu i wymóg klasycznych zawiasów (GTV stosuje zawiasy + siłownik gazowy).</p>
 */
@ExtendWith(MockitoExtension.class)
class GasGtvLiftMechanismStrategyTest {

    @Mock
    private GasLiftCalculator gasLiftCalculator;

    @InjectMocks
    private GasGtvLiftMechanismStrategy strategy;

    @Test
    void shouldReportGasGtvType() {
        assertThat(strategy.type()).isEqualTo(LiftMechanismTypeEnum.GAS_GTV);
    }

    @Test
    void shouldRequireClassicHinges() {
        assertThat(strategy.requiresClassicHinges()).isTrue();
    }

    @Test
    void shouldDelegateLiftCalculationToGasLiftCalculator() {
        LiftComponent expected = LiftComponent.builder().model("GTV").force("80N").quantity(2).build();
        when(gasLiftCalculator.calcGTV(600, 400, "ctx")).thenReturn(expected);

        LiftCalculationInput input = LiftCalculationInput.builder()
                .frontWidthMm(600)
                .frontHeightMm(400)
                .context("ctx")
                .build();

        List<ComponentDto> result = strategy.calculateLift(input);

        assertThat(result).containsExactly(expected);
        verify(gasLiftCalculator).calcGTV(600, 400, "ctx");
    }

    @Test
    void shouldSelectReverseStrutsForDropDownFlap() {
        LiftComponent expected = LiftComponent.builder().model("GTV_DOWN_80N").force("80N").quantity(2).build();
        when(gasLiftCalculator.calcGtvDropDown(600, 400, "ctx")).thenReturn(expected);

        LiftCalculationInput input = LiftCalculationInput.builder()
                .frontWidthMm(600)
                .frontHeightMm(400)
                .dropDown(true)
                .context("ctx")
                .build();

        assertThat(strategy.calculateLift(input)).containsExactly(expected);
    }
}
