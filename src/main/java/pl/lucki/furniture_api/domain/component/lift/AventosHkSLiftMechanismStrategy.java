package pl.lucki.furniture_api.domain.component.lift;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Strategia podnośnika Blum Aventos HK-S (mechanizm {@link LiftMechanismTypeEnum#AVENTOS_HK_S}).
 *
 * <p>Pojedynczy mały front uchylny do góry — np. nad lodówką (KH 180–600, FG = front + 2× uchwyt). Montaż na froncie —
 * bez klasycznych zawiasów; wspiera wariant Tip-On (front bezuchwytowy) oraz opcjonalny trzeci mechanizm. Dobór
 * mechanizmu (20K2B00.06/2C00.06/2E00.06 + warianty Tip-On) realizuje {@link AventosLiftCalculator}. LF powyżej
 * standardowego zakresu dwóch mechanizmów jest ostrzeżeniem (sugestia trzeciego mechanizmu), nie twardym błędem.</p>
 */
@Component
public class AventosHkSLiftMechanismStrategy extends AbstractAventosLiftMechanismStrategy {

    public AventosHkSLiftMechanismStrategy(AventosLiftCalculator calculator,
            ComponentCatalogService componentCatalogService) {
        super(calculator, componentCatalogService);
    }

    @Override
    public LiftMechanismTypeEnum type() {
        return LiftMechanismTypeEnum.AVENTOS_HK_S;
    }
}
