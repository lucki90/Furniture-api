package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Component;

/**
 * Validator for BASE_DISHWASHER_FREESTANDING (visualization only). Wide dimension range — no boards are calculated.
 * (H:600–950, W:300–900, D:400–700)
 */
@Component
public class BaseDishwasherFreestandingKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    @Override
    protected int getHeightMin() {
        return 600;
    }

    @Override
    protected int getHeightMax() {
        return 950;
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
        return 400;
    }

    @Override
    protected int getDepthMax() {
        return 700;
    }
    // No shelf validation — freestanding dishwasher, visualization only
    // No varnished-front validation — no front board
}
