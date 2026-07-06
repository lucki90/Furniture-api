package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for BASE_DISHWASHER kitchen cabinet.
 *
 * <p>Validated constraints:</p>
 * <ul>
 *   <li>Height: 600–900mm (corpus height, without plinth/countertop)</li>
 *   <li>Width: 450 or 600mm only (standard dishwasher opening widths)</li>
 *   <li>Depth: 400–700mm</li>
 * </ul>
 */
@Component
public class BaseDishwasherKitchenCabinetValidator implements KitchenCabinetValidator {

    private static final int HEIGHT_MIN = 600;
    private static final int HEIGHT_MAX = 900;

    private static final Set<Integer> ALLOWED_WIDTHS = Set.of(450, 600);

    private static final int DEPTH_MIN = 400;
    private static final int DEPTH_MAX = 700;

    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String MSG_HEIGHT = "Height must be in the range %d-%d mm|height=%s";
    private static final String MSG_WIDTH = "Dishwasher width must be 450 or 600mm|width=%s";
    private static final String MSG_DEPTH = "Depth must be between %d and %d mm|depth=%s";

    private static void validateHeight(CabinetRequest request, List<String> errors) {
        int height = request.getHeight();
        if (height < HEIGHT_MIN || height > HEIGHT_MAX) {
            errors.add(String.format(MSG_HEIGHT, HEIGHT_MIN, HEIGHT_MAX, height));
        }
    }

    private static void validateWidth(CabinetRequest request, List<String> errors) {
        int width = request.getWidth();
        if (!ALLOWED_WIDTHS.contains(width)) {
            errors.add(String.format(MSG_WIDTH, width));
        }
    }

    private static void validateDepth(CabinetRequest request, List<String> errors) {
        int depth = request.getDepth();
        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format(MSG_DEPTH, DEPTH_MIN, DEPTH_MAX, depth));
        }
    }

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        if (request == null) {
            errors.add(REQ_NULL);
            throw new KitchenServiceValidationException(errors);
        }

        validateHeight(request, errors);
        validateWidth(request, errors);
        validateDepth(request, errors);
        VarnishedFrontMaterialValidator.validate(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }
}
