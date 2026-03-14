package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for UPPER_HOOD kitchen cabinet (cabinet housing a cooktop hood/extractor fan).
 *
 * <p>Validated constraints:</p>
 * <ul>
 *   <li>Width: 450–1200mm in 50mm steps (aligned with standard cooktop and hood widths)</li>
 *   <li>Height: 300–720mm (300mm for slim models, 720mm for taller models with storage zone)</li>
 *   <li>Depth: 280–400mm (hood cabinets shallower than base cabinets)</li>
 *   <li>Hood screen height: 50–200mm when enabled</li>
 * </ul>
 */
@Component
public class UpperHoodKitchenCabinetValidator implements KitchenCabinetValidator {

    private static final int WIDTH_MIN = 450;
    private static final int WIDTH_MAX = 1200;
    private static final int WIDTH_STEP = 50;

    private static final int HEIGHT_MIN = 300;
    private static final int HEIGHT_MAX = 720;

    private static final int DEPTH_MIN = 280;
    private static final int DEPTH_MAX = 400;

    private static final int HOOD_SCREEN_MIN = 50;
    private static final int HOOD_SCREEN_MAX = 200;

    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String MSG_WIDTH_RANGE = "Width must be between %d and %d mm|width=%s";
    private static final String MSG_WIDTH_STEP = "Width must increase in %d mm steps (e.g. 450, 500, 600)|width=%s";
    private static final String MSG_HEIGHT = "Height must be in the range %d–%d mm|height=%s";
    private static final String MSG_DEPTH = "Depth must be between %d and %d mm|depth=%s";
    private static final String MSG_HOOD_SCREEN = "Hood screen height must be between %d and %d mm|hoodScreenHeightMm=%s";

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        if (request == null) {
            errors.add(REQ_NULL);
            throw new KitchenServiceValidationException(errors);
        }

        validateWidth(request, errors);
        validateHeight(request, errors);
        validateDepth(request, errors);
        validateHoodScreen(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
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

    private static void validateDepth(CabinetRequest request, List<String> errors) {
        int depth = request.getDepth();
        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format(MSG_DEPTH, DEPTH_MIN, DEPTH_MAX, depth));
        }
    }

    private static void validateHoodScreen(CabinetRequest request, List<String> errors) {
        if (request.isHoodScreenEnabled()) {
            int h = request.getHoodScreenHeightMm();
            if (h < HOOD_SCREEN_MIN || h > HOOD_SCREEN_MAX) {
                errors.add(String.format(MSG_HOOD_SCREEN, HOOD_SCREEN_MIN, HOOD_SCREEN_MAX, h));
            }
        }
    }
}
