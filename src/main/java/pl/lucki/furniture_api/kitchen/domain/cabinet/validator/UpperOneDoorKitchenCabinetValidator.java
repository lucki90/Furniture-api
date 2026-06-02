package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

/**
 * Validator for UPPER_ONE_DOOR kitchen cabinet (H:600-1200, W:300-600, D:250-400, shelves:0-4).
 */
@Component
public class UpperOneDoorKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    @Override
    protected int getHeightMin() {
        return 600;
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
        return 600;
    }  // 1-door max 600mm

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
}
