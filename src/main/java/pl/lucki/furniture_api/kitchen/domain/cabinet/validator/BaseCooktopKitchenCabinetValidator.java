package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CooktopFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for BASE_COOKTOP kitchen cabinet (cabinet under a cooktop/hob).
 *
 * <p>Validated constraints:</p>
 * <ul>
 *   <li>Height: 600–900mm (corpus height, without plinth/countertop)</li>
 *   <li>Width: 450–900mm in 50mm steps (matching standard cooktop widths: 45, 60, 75, 80, 90cm)</li>
 *   <li>Depth: 400–700mm</li>
 *   <li>Drawer quantity: 2–3 (only when cooktopFrontType=DRAWERS)</li>
 *   <li>Varnished front requires MDF material</li>
 * </ul>
 */
@Component
public class BaseCooktopKitchenCabinetValidator implements KitchenCabinetValidator {

    private static final int HEIGHT_MIN = 600;
    private static final int HEIGHT_MAX = 900;

    private static final int WIDTH_MIN = 450;
    private static final int WIDTH_MAX = 900;
    private static final int WIDTH_STEP = 50;

    private static final int DEPTH_MIN = 400;
    private static final int DEPTH_MAX = 700;

    private static final int DRAWER_MIN = 2;
    private static final int DRAWER_MAX = 3;

    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String MSG_HEIGHT = "Height must be in the range %d–%d mm|height=%s";
    private static final String MSG_WIDTH_RANGE = "Width must be between %d and %d mm|width=%s";
    private static final String MSG_WIDTH_STEP = "Width must increase in %d mm steps (e.g. 450, 500, 600)|width=%s";
    private static final String MSG_DEPTH = "Depth must be between %d and %d mm|depth=%s";
    private static final String MSG_DRAWER_QTY = "Drawer quantity for cooktop cabinet must be %d–%d|drawerQuantity=%s";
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
        validateDrawerQuantity(request, errors);
        validateVarnishedFront(request, errors);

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
            errors.add(String.format(MSG_WIDTH_RANGE, WIDTH_MIN, WIDTH_MAX, width));
        } else if ((width - WIDTH_MIN) % WIDTH_STEP != 0) {
            errors.add(String.format(MSG_WIDTH_STEP, WIDTH_STEP, width));
        }
    }

    private static void validateDepth(CabinetRequest request, List<String> errors) {
        int depth = request.getDepth();
        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format(MSG_DEPTH, DEPTH_MIN, DEPTH_MAX, depth));
        }
    }

    private static void validateDrawerQuantity(CabinetRequest request, List<String> errors) {
        if (request.getCooktopFrontType() == CooktopFrontTypeEnum.DRAWERS) {
            var drawerRequest = request.getDrawerRequest();
            int qty = (drawerRequest != null) ? drawerRequest.getDrawerQuantity() : 0;
            if (qty < DRAWER_MIN || qty > DRAWER_MAX) {
                errors.add(String.format(MSG_DRAWER_QTY, DRAWER_MIN, DRAWER_MAX, qty));
            }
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
}
