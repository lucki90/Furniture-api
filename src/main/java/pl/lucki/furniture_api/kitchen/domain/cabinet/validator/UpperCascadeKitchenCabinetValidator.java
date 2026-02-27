package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator dla szafki wiszącej kaskadowej (UPPER_CASCADE).
 * Szafka składa się z 2 segmentów o różnych głębokościach.
 *
 * Logika głębokości:
 *   - Dolny segment (płytszy, bliżej blatu):  250-400 mm
 *   - Górny segment (głębszy, bliżej sufitu): 300-560 mm
 *
 * Wymiary walidowane (depth = górny segment):
 *   - Wysokość: 200-1800mm (suma obu segmentów)
 *   - Szerokość: 200-900mm (krok 50mm)
 *   - Głębokość: 300-560mm (głębokość górnego, głębszego segmentu)
 */
@Component
public class UpperCascadeKitchenCabinetValidator implements KitchenCabinetValidator {

    private static final int HEIGHT_MIN = 200;
    private static final int HEIGHT_MAX = 1800;

    private static final int WIDTH_MIN = 200;
    private static final int WIDTH_MAX = 900;
    private static final int WIDTH_STEP = 50;

    private static final int DEPTH_MIN = 300;  // górny (głębszy) segment: min 300mm
    private static final int DEPTH_MAX = 560;  // górny (głębszy) segment: max 560mm

    private static final int SHELF_Q_MIN = 0;
    private static final int SHELF_Q_MAX = 6;

    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String MSG_HEIGHT = "Cascade cabinet total height must be in the range %d-%d mm|height=%s";
    private static final String MSG_WIDTH_RANGE = "Width must be between %d and %d mm|width=%s";
    private static final String MSG_WIDTH_STEP = "Width must increase in %d mm steps (e.g. 200, 250, 300)|width=%s";
    private static final String MSG_DEPTH = "Depth (upper, deeper segment) must be between %d and %d mm|depth=%s";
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
        if (shelfQuantity < SHELF_Q_MIN || shelfQuantity > SHELF_Q_MAX) {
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
