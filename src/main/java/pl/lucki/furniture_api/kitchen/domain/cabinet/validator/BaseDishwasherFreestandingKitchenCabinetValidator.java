package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for BASE_DISHWASHER_FREESTANDING kitchen cabinet (visualization only).
 *
 * <p>Validated constraints:</p>
 * <ul>
 *   <li>Height: 600–950mm (corpus height, without plinth)</li>
 *   <li>Width: 300–900mm (freestanding appliances vary)</li>
 *   <li>Depth: 400–700mm</li>
 * </ul>
 */
@Component
public class BaseDishwasherFreestandingKitchenCabinetValidator implements KitchenCabinetValidator {

    private static final int HEIGHT_MIN = 600;
    private static final int HEIGHT_MAX = 950;

    private static final int WIDTH_MIN = 300;
    private static final int WIDTH_MAX = 900;

    private static final int DEPTH_MIN = 400;
    private static final int DEPTH_MAX = 700;

    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String MSG_HEIGHT = "Height must be in the range %d-%d mm|height=%s";
    private static final String MSG_WIDTH = "Width must be between %d and %d mm|width=%s";
    private static final String MSG_DEPTH = "Depth must be between %d and %d mm|depth=%s";

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        if (request == null) {
            errors.add(REQ_NULL);
            throw new KitchenServiceValidationException(errors);
        }

        validateHeight(request, errors);
        validateWidth(request, errors);
        validateDepth(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }

    private static void validateHeight(CabinetRequest request, List<String> errors) {
        int height = request.getHeight();
        if (height < HEIGHT_MIN || height > HEIGHT_MAX) {
            errors.add(String.format(MSG_HEIGHT, HEIGHT_MIN, HEIGHT_MAX, height));
        }
    }

    private static void validateWidth(CabinetRequest request, List<String> errors) {
        int width = request.getWidth();
        if (width < WIDTH_MIN || width > WIDTH_MAX) {
            errors.add(String.format(MSG_WIDTH, WIDTH_MIN, WIDTH_MAX, width));
        }
    }

    private static void validateDepth(CabinetRequest request, List<String> errors) {
        int depth = request.getDepth();
        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format(MSG_DEPTH, DEPTH_MIN, DEPTH_MAX, depth));
        }
    }
}
