package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

/**
 * Validator for UPPER_TWO_DOOR kitchen cabinet (H:300–900, W:400–900, D:250–400, shelves:0–4). Min width 400mm —
 * two-door cabinet requires room for both doors.
 */
@Component
public class UpperTwoDoorsKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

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
        return 400;
    }  // 2-door min 400mm

    @Override
    protected int getWidthMax() {
        return CabinetConstraints.UPPER_WIDTH_MAX;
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
