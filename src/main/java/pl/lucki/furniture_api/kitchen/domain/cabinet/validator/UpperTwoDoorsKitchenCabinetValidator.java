package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator dla szafki wiszącej z dwojgiem drzwi (UPPER_TWO_DOOR).
 * Wymiary korpusu szafki wiszącej:
 *   - Wysokość: 300-900mm
 *   - Szerokość: 400-900mm (krok 50mm) — min 400 bo 2 drzwi
 *   - Głębokość: 250-400mm
 *   - Półki: 0-4
 */
@Component
public class UpperTwoDoorsKitchenCabinetValidator implements KitchenCabinetValidator {

    // Wysokość korpusu szafki wiszącej
    private static final int HEIGHT_MIN = CabinetConstraints.UPPER_HEIGHT_MIN;  // 300
    private static final int HEIGHT_MAX = CabinetConstraints.UPPER_HEIGHT_MAX;  // 900

    private static final int WIDTH_MIN = 400;   // Szafka 2-drzwiowa min 400mm
    private static final int WIDTH_MAX = CabinetConstraints.UPPER_WIDTH_MAX;    // 900
    private static final int WIDTH_STEP = 50;

    private static final int DEPTH_MIN = CabinetConstraints.UPPER_DEPTH_MIN;    // 250
    private static final int DEPTH_MAX = CabinetConstraints.UPPER_DEPTH_MAX;    // 400

    private static final int SHELF_Q_MIN = 0;
    private static final int SHELF_Q_MAX = 4;

    // error messages
    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String MSG_HEIGHT = "Height must be in the range %d-%d mm|height=%s";
    private static final String MSG_WIDTH_RANGE = "Width must be between %d and %d mm|width=%s";
    private static final String MSG_WIDTH_STEP = "Width must increase in %d mm steps (e.g. 400, 450, 500)|width=%s";
    private static final String MSG_DEPTH = "Depth must be between %d and %d mm|depth=%s";
    private static final String MSG_SHELF_Q = "Shelf quantity must be between %d and %d|shelfQuantity=%s";
    private static final String MSG_FRONT_MATERIAL_NULL = "Varnished front requires specifying front material (MDF)|frontMaterial=null";
    private static final String MSG_FRONT_MATERIAL_WRONG = "Varnished front must use MDF material|frontMaterial=%s";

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
        validateVarnishedFront(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }

    private void validateVarnishedFront(CabinetRequest request, List<String> errors) {
        if (request.isVarnishedFront()) {
            if (request.getMaterialRequest() == null || request.getMaterialRequest().getFrontMaterial() == null) {
                errors.add(MSG_FRONT_MATERIAL_NULL);
            } else if (!Objects.equals(request.getMaterialRequest().getFrontMaterial(), MaterialCode.BOARD_MDF)) {
                errors.add(String.format(MSG_FRONT_MATERIAL_WRONG, request.getMaterialRequest().getFrontMaterial()));
            }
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
