package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import org.springframework.stereotype.Component;

/**
 * Validator for BASE_TWO_DOOR kitchen cabinet (H:680–760, W:600–1200, D:500–560, shelves:0–4).
 * Width range aligned with book "Jak zrobić meble kuchenne na wymiar" T. Wasiak v.2.3 str. 40 (sugerowane 600–1200mm
 * dla szafki 2-frontowej).
 */
@Component
public class BaseTwoDoorsKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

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
        return 600;
    }

    @Override
    protected int getWidthMax() {
        return 1200;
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
