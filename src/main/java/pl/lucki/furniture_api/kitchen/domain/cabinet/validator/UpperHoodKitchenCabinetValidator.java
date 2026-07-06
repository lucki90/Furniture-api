package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Validator for UPPER_HOOD kitchen cabinet (H:300-720, W:450-1200, D:280-400). Also validates optional hood-screen
 * height (50-200mm when enabled).
 */
@Component
public class UpperHoodKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    private static final int HOOD_SCREEN_MIN = 50;
    private static final int HOOD_SCREEN_MAX = 200;
    private static final String MSG_HOOD_SCREEN =
            "Hood screen height must be between %d and %d mm|hoodScreenHeightMm=%s";

    @Override
    protected int getHeightMin() {
        return 300;
    }

    @Override
    protected int getHeightMax() {
        return 720;
    }

    @Override
    protected int getWidthMin() {
        return 450;
    }

    @Override
    protected int getWidthMax() {
        return 1200;
    }

    @Override
    protected int getDepthMin() {
        return 280;
    }

    @Override
    protected int getDepthMax() {
        return 400;
    }

    // No shelf validation - hood cabinet has no shelves (interior used by the hood).
    @Override
    protected boolean hasVarnishedFrontValidation() {
        return true;
    }

    @Override
    protected void additionalValidations(CabinetRequest request, List<String> errors) {
        if (request.isHoodScreenEnabled()) {
            int h = request.getHoodScreenHeightMm();
            if (h < HOOD_SCREEN_MIN || h > HOOD_SCREEN_MAX) {
                errors.add(String.format(MSG_HOOD_SCREEN, HOOD_SCREEN_MIN, HOOD_SCREEN_MAX, h));
            }
        }
    }
}
