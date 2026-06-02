package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

/**
 * Validator for UPPER_TWO_DOOR kitchen cabinet (H:600-1200, W:600-1000, D:250-400, shelves:0-4).
 */
@Component
public class UpperTwoDoorsKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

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
        return 600;
    }

    @Override
    protected int getWidthMax() {
        return 1000;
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
}
