package pl.lucki.furniture_api.domain.component.lift;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Strategia podnośnika gazowego GTV (mechanizm {@link LiftMechanismTypeEnum#GAS_GTV}).
 *
 * <p>Cienki adapter na istniejący {@link GasLiftCalculator} — cała logika doboru siły/ilości z bazowej matrycy
 * (tabela {@code gas_lift_matrix}) zostaje w kalkulatorze GTV. Świadomie NIE rozszerzamy kalkulatora do uniwersalnego
 * silnika; pozostaje on wyłącznie kalkulatorem GTV.</p>
 */
@Component
@RequiredArgsConstructor
public class GasGtvLiftMechanismStrategy implements LiftMechanismStrategy {

    private final GasLiftCalculator gasLiftCalculator;

    @Override
    public LiftMechanismTypeEnum type() {
        return LiftMechanismTypeEnum.GAS_GTV;
    }

    @Override
    public List<ComponentDto> calculateLift(LiftCalculationInput input) {
        if (input.dropDown()) {
            return List.of(gasLiftCalculator.calcGtvDropDown(
                    input.frontWidthMm(), input.frontHeightMm(), input.context()));
        }
        return List.of(gasLiftCalculator.calcGTV(input.frontWidthMm(), input.frontHeightMm(), input.context()));
    }
}
