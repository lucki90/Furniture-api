package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator dla szafki wiszącej otwartej — bez drzwi (UPPER_OPEN_SHELF).
 * Wymiary korpusu szafki wiszącej:
 *   - Wysokość: 300-900mm
 *   - Szerokość: 200-900mm (krok 50mm)
 *   - Głębokość: 250-400mm
 *   - Półki: 1-6 (minimum 1 — otwarta półka musi mieć przynajmniej jedną)
 *
 * Brak walidacji varnishedFront — szafka nie ma frontu (OPEN).
 */
@Component
public class UpperOpenShelfKitchenCabinetValidator implements KitchenCabinetValidator {

    // Wysokość korpusu szafki wiszącej
    private static final int HEIGHT_MIN = CabinetConstraints.UPPER_HEIGHT_MIN;  // 300
    private static final int HEIGHT_MAX = CabinetConstraints.UPPER_HEIGHT_MAX;  // 900

    private static final int WIDTH_MIN = CabinetConstraints.UPPER_WIDTH_MIN;    // 200
    private static final int WIDTH_MAX = CabinetConstraints.UPPER_WIDTH_MAX;    // 900
    private static final int WIDTH_STEP = 50;

    private static final int DEPTH_MIN = CabinetConstraints.UPPER_DEPTH_MIN;    // 250
    private static final int DEPTH_MAX = CabinetConstraints.UPPER_DEPTH_MAX;    // 400

    private static final int SHELF_Q_MIN = 1;   // Otwarta półka — min 1 półka
    private static final int SHELF_Q_MAX = 6;

    // error messages
    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String MSG_HEIGHT = "Height must be in the range %d-%d mm|height=%s";
    private static final String MSG_WIDTH_RANGE = "Width must be between %d and %d mm|width=%s";
    private static final String MSG_WIDTH_STEP = "Width must increase in %d mm steps (e.g. 200, 250, 300)|width=%s";
    private static final String MSG_DEPTH = "Depth must be between %d and %d mm|depth=%s";
    private static final String MSG_SHELF_Q = "Shelf quantity must be between %d and %d|shelfQuantity=%s";

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        if (request == null) {
            errors.add(REQ_NULL);
            throw new KitchenServiceValidationException(errors);
        }

        validateHeight(request, errors);
        validateWidth(request, errors);
        validateDepth(request, errors);
        validateShelfs(request, errors);
        // Brak walidacji varnishedFront — OPEN nie ma frontu

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }

    private static void validateShelfs(CabinetRequest request, List<String> errors) {
        int shelfQuantity = request.getShelfQuantity();
        if (shelfQuantity > SHELF_Q_MAX || shelfQuantity < SHELF_Q_MIN) {
            errors.add(String.format(MSG_SHELF_Q, SHELF_Q_MIN, SHELF_Q_MAX, shelfQuantity));
        }
    }

    private static void validateDepth(CabinetRequest request, List<String> errors) {
        int depth = request.getDepth();
        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format(MSG_DEPTH, DEPTH_MIN, DEPTH_MAX, depth));
        }
    }

    private static void validateWidth(CabinetRequest request, List<String> errors) {
        int width = request.getWidth();
        if (width < WIDTH_MIN || width > WIDTH_MAX) {
            errors.add(String.format(MSG_WIDTH_RANGE, WIDTH_MIN, WIDTH_MAX, width));
        } else if ((width - WIDTH_MIN) % WIDTH_STEP != 0) {
            errors.add(String.format(MSG_WIDTH_STEP, WIDTH_STEP, width));
        }
    }

    private static void validateHeight(CabinetRequest request, List<String> errors) {
        int height = request.getHeight();
        if (height < HEIGHT_MIN || height > HEIGHT_MAX) {
            errors.add(String.format(MSG_HEIGHT, HEIGHT_MIN, HEIGHT_MAX, height));
        }
    }
}
