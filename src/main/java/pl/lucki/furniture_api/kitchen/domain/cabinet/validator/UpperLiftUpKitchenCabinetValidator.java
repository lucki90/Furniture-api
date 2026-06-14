package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Validator for UPPER_LIFT_UP kitchen cabinet (H:180-1200, W:300-900, D:250-400, shelves:0-4).
 *
 * <p><strong>V2A (warianty podnośnika):</strong> zakresy wymiarowe są wspólne (suma zakresów) dla wszystkich
 * mechanizmów ({@code GAS_GTV}, {@code AVENTOS_HK_TOP}, {@code AVENTOS_HK_S}, {@code AVENTOS_HF_TOP}). Wysokość 180–1200
 * mm to suma zakresów korpusu: HK-S od 180 mm, HF top do 1200 mm. Dobór konkretnego modelu/siły podnośnika oraz
 * twarde ograniczenia per mechanizm (np. HK top maks. waga frontu, zakresy KH/KB/LT każdego systemu Aventos) odbywają
 * się na poziomie strategii podnośnika (warstwa {@code domain.component.lift}) — niezgodna konfiguracja kończy się
 * tam błędem 422.</p>
 *
 * <p><strong>Fronty asymetryczne (TKH, doc §10.4):</strong> pole {@code hfUpperFrontHeightMm} jest dozwolone
 * wyłącznie dla mechanizmu {@code AVENTOS_HF_TOP} (front składany z 2 skrzydeł) i musi być dodatnie oraz mniejsze
 * od wysokości korpusu. Warunek „większy front u góry" i dobór wg {@code TKH = 2 × górny + szczelina} egzekwuje
 * {@code AventosLiftCalculator}. {@code null} = front symetryczny (zachowanie V1).</p>
 */
@Component
public class UpperLiftUpKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    protected static final String MSG_HF_ASYMMETRY_WRONG_MECHANISM =
            "Asymmetric front (hfUpperFrontHeightMm) is allowed only for AVENTOS_HF_TOP|liftMechanismType=%s";
    protected static final String MSG_HF_ASYMMETRY_RANGE =
            "Upper front height must be positive and lower than cabinet height|hfUpperFrontHeightMm=%s";

    @Override
    protected int getHeightMin() {
        return 180;
    }

    @Override
    protected int getHeightMax() {
        return 1200;
    }

    @Override
    protected int getWidthMin() {
        return 300;
    }

    @Override
    protected int getWidthMax() {
        return 900;
    }

    @Override
    protected int getDepthMin() {
        return CabinetConstraints.UPPER_DEPTH_MIN;
    }

    @Override
    protected int getDepthMax() {
        return CabinetConstraints.UPPER_DEPTH_MAX;
    }

    @Override
    protected Integer getShelfMax() {
        return 4;
    }

    @Override
    protected boolean hasVarnishedFrontValidation() {
        return true;
    }

    @Override
    protected void additionalValidations(CabinetRequest request, List<String> errors) {
        Integer upperFrontHeight = request.getHfUpperFrontHeightMm();
        if (upperFrontHeight == null) {
            return;
        }
        if (request.getLiftMechanismType() != LiftMechanismTypeEnum.AVENTOS_HF_TOP) {
            errors.add(String.format(MSG_HF_ASYMMETRY_WRONG_MECHANISM, request.getLiftMechanismType()));
        }
        if (upperFrontHeight <= 0 || upperFrontHeight >= request.getHeight()) {
            errors.add(String.format(MSG_HF_ASYMMETRY_RANGE, upperFrontHeight));
        }
    }
}
