package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Component;

/**
 * Validator for BASE_ONE_DOOR kitchen cabinet (H:680–760, W:200–600, D:500–560, shelves:0–4).
 */
@Component
public class BaseOneDoorKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    @Override
    protected int getHeightMin() {
        return 680;
    }

    @Override
    protected int getHeightMax() {
        return 760;
    }

    @Override
    protected int getWidthMin() {
        return 200;
    }

    @Override
    protected int getWidthMax() {
        return 600;
    }

    @Override
    protected int getDepthMin() {
        return 500;
    }

    @Override
    protected int getDepthMax() {
        return 560;
    }

    @Override
    protected Integer getShelfMax() {
        return 4;
    }

    @Override
    protected boolean hasVarnishedFrontValidation() {
        return true;
    }
}
