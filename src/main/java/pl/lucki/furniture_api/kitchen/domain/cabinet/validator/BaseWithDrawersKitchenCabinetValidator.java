package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for base kitchen cabinet with drawers.
 *
 * <p>Validates:</p>
 * <ul>
 *   <li>Height: 680-760mm (corpus height, without plinth and countertop)</li>
 *   <li>Width: 300-600mm in 50mm steps</li>
 *   <li>Depth: 500-560mm</li>
 *   <li>Drawer quantity: 2-6 drawers</li>
 *   <li>Drawer model must be specified</li>
 * </ul>
 */
@Component
public class BaseWithDrawersKitchenCabinetValidator implements KitchenCabinetValidator {

    // Wysokość korpusu (użytkownik podaje bezpośrednio, bez cokołu i blatu)
    private static final int HEIGHT_MIN = 680;
    private static final int HEIGHT_MAX = 760;

    // Width constraints - drawer cabinets typically 300-600mm
    private static final int WIDTH_MIN = 300;
    private static final int WIDTH_MAX = 600;
    private static final int WIDTH_STEP = 50;

    // Depth constraints
    private static final int DEPTH_MIN = 500;
    private static final int DEPTH_MAX = 560;

    // Drawer constraints
    private static final int DRAWER_Q_MIN = 2;
    private static final int DRAWER_Q_MAX = 6;

    // Error messages
    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String MSG_HEIGHT = "Height must be in the range %d-%d mm|height=%s";
    private static final String MSG_WIDTH_RANGE = "Width must be between %d and %d mm|width=%s";
    private static final String MSG_WIDTH_STEP = "Width must increase in %d mm steps (e.g. 300, 350, 400)|width=%s";
    private static final String MSG_DEPTH = "Depth must be between %d and %d mm|depth=%s";
    private static final String MSG_DRAWER_Q = "Drawer quantity must be between %d and %d|drawerQuantity=%s";
    private static final String MSG_DRAWER_MODEL_NULL = "Drawer model must be specified|drawerModel=null";
    private static final String MSG_DRAWER_REQUEST_NULL = "Drawer request must not be null|drawerRequest=null";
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
        validateDrawers(request, errors);
        validateVarnishedFront(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }

    private void validateDrawers(CabinetRequest request, List<String> errors) {
        DrawerRequest drawerRequest = request.getDrawerRequest();

        if (drawerRequest == null) {
            errors.add(MSG_DRAWER_REQUEST_NULL);
            return;
        }

        if (drawerRequest.getDrawerModel() == null) {
            errors.add(MSG_DRAWER_MODEL_NULL);
        }

        int drawerQuantity = drawerRequest.getDrawerQuantity();
        if (drawerQuantity < DRAWER_Q_MIN || drawerQuantity > DRAWER_Q_MAX) {
            errors.add(String.format(MSG_DRAWER_Q, DRAWER_Q_MIN, DRAWER_Q_MAX, drawerQuantity));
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
