package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Service;

/**
 * Validator for BASE_FRIDGE_FREESTANDING (freestanding refrigerator — visualization only). Very wide dimension range —
 * no boards are calculated. (H:200–2600, W:200–1600, D:200–1000)
 */
@Service
public class BaseFridgeFreestandingKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    @Override
    protected int getHeightMin() {
        return 200;
    }

    @Override
    protected int getHeightMax() {
        return 2600;
    }

    @Override
    protected int getWidthMin() {
        return 200;
    }

    @Override
    protected int getWidthMax() {
        return 1600;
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
