package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

/**
 * Validator for UPPER_ONE_DOOR kitchen cabinet (H:300–900, W:200–600, D:250–400, shelves:0–4).
 */
@Component
public class UpperOneDoorKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    @Override
    protected int getHeightMin() {
        return CabinetConstraints.UPPER_HEIGHT_MIN;
    }

    @Override
    protected int getHeightMax() {
        return CabinetConstraints.UPPER_HEIGHT_MAX;
    }

    @Override
    protected int getWidthMin() {
        return CabinetConstraints.UPPER_WIDTH_MIN;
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
