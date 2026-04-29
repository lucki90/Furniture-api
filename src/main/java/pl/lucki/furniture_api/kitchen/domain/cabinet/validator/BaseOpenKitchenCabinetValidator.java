package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Component;

/**
 * Validator for BASE_OPEN kitchen cabinet (H:680-760, W:150-900, D:500-560, shelves:0-4, no front).
 */
@Component
public class BaseOpenKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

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
        return 150;
    }

    @Override
    protected int getWidthMax() {
        return 900;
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
}
