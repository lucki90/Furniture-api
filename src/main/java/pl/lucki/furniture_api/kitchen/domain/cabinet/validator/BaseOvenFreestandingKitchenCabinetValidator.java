package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Service;

/**
 * Validator for BASE_OVEN_FREESTANDING (freestanding oven + cooktop, visualization only). Very wide dimension range —
 * no boards are calculated. (H:300–2000, W:200–1200, D:200–1000)
 */
@Service
public class BaseOvenFreestandingKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    @Override
    protected int getHeightMin() {
        return 300;
    }

    @Override
    protected int getHeightMax() {
        return 2000;
    }

    @Override
    protected int getWidthMin() {
        return 200;
    }

    @Override
    protected int getWidthMax() {
        return 1200;
    }

    @Override
    protected int getDepthMin() {
        return 200;
    }

    @Override
    protected int getDepthMax() {
        return 1000;
    }
    // No shelf / varnished-front validation — visualization only
}
