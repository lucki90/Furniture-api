package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Component;

/**
 * Validator for BASE_ONE_DOOR kitchen cabinet (H:680–760, W:300–600, D:500–560, shelves:0–4).
 * Width range aligned with book "Jak zrobić meble kuchenne na wymiar" T. Wasiak v.2.3 str. 40 (sugerowane 300–600mm
 * dla szafki 1-frontowej).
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
        return 300;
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
