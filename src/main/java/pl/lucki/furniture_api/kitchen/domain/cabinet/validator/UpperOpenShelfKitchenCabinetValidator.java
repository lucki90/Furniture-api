package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

/**
 * Validator for UPPER_OPEN_SHELF kitchen cabinet (H:300–900, W:200–900, D:250–400, shelves:1–6, no front → no
 * varnished-front check). Minimum 1 shelf — an open shelf must have at least one shelf.
 */
@Component
public class UpperOpenShelfKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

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
    protected int getShelfMin() {
        return 1;
    }  // open shelf — at least 1

    @Override
    protected Integer getShelfMax() {
        return 6;
    }
    // No varnished-front validation — UPPER_OPEN_SHELF has no front
}
