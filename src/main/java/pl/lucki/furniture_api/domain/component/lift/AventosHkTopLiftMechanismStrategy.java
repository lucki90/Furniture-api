package pl.lucki.furniture_api.domain.component.lift;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Strategia podnośnika Blum Aventos HK top (mechanizm {@link LiftMechanismTypeEnum#AVENTOS_HK_TOP}).
 *
 * <p>Pojedynczy front uchylny do góry (KH 205–600, FG = front + 2× uchwyt, maks. 18 kg). Montaż wyłącznie na froncie —
 * bez klasycznych zawiasów. Dobór mechanizmu (22K2300/2500/2700/2900) realizuje {@link AventosLiftCalculator} wg
 * zakresów {@code LF = KH × FG}.</p>
 */
@Component
public class AventosHkTopLiftMechanismStrategy extends AbstractAventosLiftMechanismStrategy {

    public AventosHkTopLiftMechanismStrategy(AventosLiftCalculator calculator,
            ComponentCatalogService componentCatalogService) {
        super(calculator, componentCatalogService);
    }

    @Override
    public LiftMechanismTypeEnum type() {
        return LiftMechanismTypeEnum.AVENTOS_HK_TOP;
    }
}
