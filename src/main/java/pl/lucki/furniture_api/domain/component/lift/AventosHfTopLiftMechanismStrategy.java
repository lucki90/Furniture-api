package pl.lucki.furniture_api.domain.component.lift;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.gasLift.LiftComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Strategia podnośnika Blum Aventos HF top (mechanizm {@link LiftMechanismTypeEnum#AVENTOS_HF_TOP}).
 *
 * <p>Front łamany / harmonijkowy z dwóch frontów (jeden nad drugim), KH 480–1200, FG = suma frontów + uchwyt.
 * Domyślnie fronty są <strong>symetryczne</strong>; opcjonalny podział asymetryczny (pole {@code hfUpperFrontHeightMm})
 * liczy dobór po TKH = 2 × wysokość górnego frontu + szczelina (§10.4).</p>
 *
 * <p>Oprócz mechanizmu bocznego HF top wymaga kompletu ramion (dobieranych po wysokości korpusu) oraz zawiasów —
 * BLUM wskazuje CLIP top 120° (górne) i zawias środkowy z zabezpieczeniem palców (między frontami), po
 * {@code requiredHingeCount} sztuk każdego (§10.9). Modele zawiasów/ramion są już zaszczepione w katalogu komponentów;
 * na starcie dostają placeholderowe ceny {@code 0.00 PLN}, dopóki biznes nie uzupełni realnego cennika.</p>
 */
@Component
public class AventosHfTopLiftMechanismStrategy extends AbstractAventosLiftMechanismStrategy {

    /**
     * Górne zawiasy CLIP top 120° (§10.9).
     */
    static final String HINGE_MODEL_CLIP_TOP_120 = "BLUM_CLIP_TOP_120";
    /**
     * Zawias środkowy między frontami z zabezpieczeniem palców (§10.9).
     */
    static final String HINGE_MODEL_CENTER_FINGER_SAFETY = "BLUM_CENTER_FINGER_SAFETY";

    public AventosHfTopLiftMechanismStrategy(AventosLiftCalculator calculator,
            ComponentCatalogService componentCatalogService) {
        super(calculator, componentCatalogService);
    }

    @Override
    public LiftMechanismTypeEnum type() {
        return LiftMechanismTypeEnum.AVENTOS_HF_TOP;
    }

    @Override
    protected void appendExtraComponents(AventosSelectionResult result, List<ComponentDto> components) {
        int frontQuantity = result.frontQuantity();

        if (result.requiredArmSku() != null) {
            components.add(LiftComponent.builder()
                    .category(ComponentCategoryEnum.LIFT.name())
                    .model(result.requiredArmSku())
                    .translationKey(resolveTranslationKey(ComponentCategoryEnum.LIFT.name(), result.requiredArmSku()))
                    .quantity(frontQuantity)
                    .build());
        }

        int hingeCount = result.requiredHingeCount();
        if (hingeCount > 0) {
            int totalHinges = Math.multiplyExact(hingeCount, frontQuantity);
            components.add(buildHinge(HINGE_MODEL_CLIP_TOP_120, totalHinges));
            components.add(buildHinge(HINGE_MODEL_CENTER_FINGER_SAFETY, totalHinges));
        }
    }

    private HingeComponent buildHinge(String modelCode, int quantity) {
        return HingeComponent.builder()
                .category(ComponentCategoryEnum.HINGE.name())
                .model(modelCode)
                .translationKey(resolveTranslationKey(ComponentCategoryEnum.HINGE.name(), modelCode))
                .quantity(quantity)
                .build();
    }
}
