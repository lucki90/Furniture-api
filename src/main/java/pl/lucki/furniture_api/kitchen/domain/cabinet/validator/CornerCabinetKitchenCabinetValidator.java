package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for corner kitchen cabinet (szafka narożna).
 *
 * <p>Validates:</p>
 * <ul>
 *   <li>Base cabinet: widthA/widthB 800-1000mm (50mm steps), depth 560mm, height 680-760mm (corpus)</li>
 *   <li>Upper cabinet: widthA/widthB 600-900mm (50mm steps), depth 300-350mm, height 600-900mm</li>
 *   <li>Mechanism restrictions: Magic Corner, carousel, Le Mans only for base cabinet</li>
 *   <li>Shelf quantity: 0-4 for base, 1-3 for upper (only with FIXED_SHELVES)</li>
 * </ul>
 */
@Component
public class CornerCabinetKitchenCabinetValidator implements KitchenCabinetValidator {

    // Base cabinet constraints
    private static final int BASE_WIDTH_MIN = 800;
    private static final int BASE_WIDTH_MAX = 1000;
    // Wysokość korpusu (użytkownik podaje bezpośrednio, bez cokołu i blatu)
    private static final int BASE_HEIGHT_MIN = 680;
    private static final int BASE_HEIGHT_MAX = 760;
    private static final int BASE_DEPTH = 560;
    private static final int BASE_SHELF_MAX = 4;

    // Upper cabinet constraints
    private static final int UPPER_WIDTH_MIN = 600;
    private static final int UPPER_WIDTH_MAX = 900;
    private static final int UPPER_HEIGHT_MIN = 600;
    private static final int UPPER_HEIGHT_MAX = 900;
    private static final int UPPER_DEPTH_MIN = 300;
    private static final int UPPER_DEPTH_MAX = 350;
    private static final int UPPER_SHELF_MIN = 1;
    private static final int UPPER_SHELF_MAX = 3;

    // Common constraints
    private static final int WIDTH_STEP = 50;

    // Error messages
    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String CORNER_REQ_NULL = "Corner cabinet requires corner configuration|cornerRequest=null";

    private static final String MSG_BASE_WIDTH_A_RANGE = "Base cabinet width A must be between %d and %d mm|widthA=%s";
    private static final String MSG_BASE_WIDTH_B_RANGE = "Base cabinet width B must be between %d and %d mm|widthB=%s";
    private static final String MSG_BASE_HEIGHT = "Base cabinet height must be between %d and %d mm|height=%s";
    private static final String MSG_BASE_DEPTH = "Base cabinet depth must be %d mm|depth=%s";
    private static final String MSG_BASE_SHELF = "Base cabinet shelf quantity must be between 0 and %d|shelfQuantity=%s";

    private static final String MSG_UPPER_WIDTH_A_RANGE = "Upper cabinet width A must be between %d and %d mm|widthA=%s";
    private static final String MSG_UPPER_WIDTH_B_RANGE = "Upper cabinet width B must be between %d and %d mm|widthB=%s";
    private static final String MSG_UPPER_HEIGHT = "Upper cabinet height must be between %d and %d mm|height=%s";
    private static final String MSG_UPPER_DEPTH = "Upper cabinet depth must be between %d and %d mm|depth=%s";
    private static final String MSG_UPPER_SHELF = "Upper cabinet shelf quantity must be between %d and %d|shelfQuantity=%s";

    private static final String MSG_WIDTH_STEP = "Width must increase in %d mm steps|width=%s";
    private static final String MSG_MECHANISM_NOT_ALLOWED = "Mechanism %s is not allowed for upper cabinet|mechanism=%s";
    private static final String MSG_MECHANISM_NULL = "Corner mechanism type is required|mechanism=null";

    private static final String MSG_FRONT_MATERIAL_NULL = "Varnished front requires specifying front material (MDF)|frontMaterial=null";
    private static final String MSG_FRONT_MATERIAL_WRONG = "Varnished front must use MDF material|frontMaterial=%s";

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        if (request == null) {
            errors.add(REQ_NULL);
            throw new KitchenServiceValidationException(errors);
        }

        CornerCabinetRequest cornerRequest = request.getCornerRequest();
        if (cornerRequest == null) {
            errors.add(CORNER_REQ_NULL);
            throw new KitchenServiceValidationException(errors);
        }

        if (cornerRequest.isUpperCabinet()) {
            validateUpperCabinet(request, cornerRequest, errors);
        } else {
            validateBaseCabinet(request, cornerRequest, errors);
        }

        validateMechanism(cornerRequest, errors);
        validateVarnishedFront(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }

    private void validateBaseCabinet(CabinetRequest request, CornerCabinetRequest corner, List<String> errors) {
        // Width A validation
        int widthA = corner.getWidthA();
        if (widthA < BASE_WIDTH_MIN || widthA > BASE_WIDTH_MAX) {
            errors.add(String.format(MSG_BASE_WIDTH_A_RANGE, BASE_WIDTH_MIN, BASE_WIDTH_MAX, widthA));
        } else if ((widthA - BASE_WIDTH_MIN) % WIDTH_STEP != 0) {
            errors.add(String.format(MSG_WIDTH_STEP, WIDTH_STEP, widthA));
        }

        // Width B validation
        int widthB = corner.getWidthB();
        if (widthB < BASE_WIDTH_MIN || widthB > BASE_WIDTH_MAX) {
            errors.add(String.format(MSG_BASE_WIDTH_B_RANGE, BASE_WIDTH_MIN, BASE_WIDTH_MAX, widthB));
        } else if ((widthB - BASE_WIDTH_MIN) % WIDTH_STEP != 0) {
            errors.add(String.format(MSG_WIDTH_STEP, WIDTH_STEP, widthB));
        }

        // Height validation
        int height = request.getHeight();
        if (height < BASE_HEIGHT_MIN || height > BASE_HEIGHT_MAX) {
            errors.add(String.format(MSG_BASE_HEIGHT, BASE_HEIGHT_MIN, BASE_HEIGHT_MAX, height));
        }

        // Depth validation
        int depth = request.getDepth();
        if (depth != BASE_DEPTH) {
            errors.add(String.format(MSG_BASE_DEPTH, BASE_DEPTH, depth));
        }

        // Shelf quantity validation (only for FIXED_SHELVES)
        if (corner.getMechanism() == CornerMechanismTypeEnum.FIXED_SHELVES) {
            Integer shelfQty = corner.getShelfQuantity();
            if (shelfQty == null || shelfQty < 0 || shelfQty > BASE_SHELF_MAX) {
                errors.add(String.format(MSG_BASE_SHELF, BASE_SHELF_MAX, shelfQty));
            }
        }
    }

    private void validateUpperCabinet(CabinetRequest request, CornerCabinetRequest corner, List<String> errors) {
        // Width A validation
        int widthA = corner.getWidthA();
        if (widthA < UPPER_WIDTH_MIN || widthA > UPPER_WIDTH_MAX) {
            errors.add(String.format(MSG_UPPER_WIDTH_A_RANGE, UPPER_WIDTH_MIN, UPPER_WIDTH_MAX, widthA));
        } else if ((widthA - UPPER_WIDTH_MIN) % WIDTH_STEP != 0) {
            errors.add(String.format(MSG_WIDTH_STEP, WIDTH_STEP, widthA));
        }

        // Width B validation
        int widthB = corner.getWidthB();
        if (widthB < UPPER_WIDTH_MIN || widthB > UPPER_WIDTH_MAX) {
            errors.add(String.format(MSG_UPPER_WIDTH_B_RANGE, UPPER_WIDTH_MIN, UPPER_WIDTH_MAX, widthB));
        } else if ((widthB - UPPER_WIDTH_MIN) % WIDTH_STEP != 0) {
            errors.add(String.format(MSG_WIDTH_STEP, WIDTH_STEP, widthB));
        }

        // Height validation
        int height = request.getHeight();
        if (height < UPPER_HEIGHT_MIN || height > UPPER_HEIGHT_MAX) {
            errors.add(String.format(MSG_UPPER_HEIGHT, UPPER_HEIGHT_MIN, UPPER_HEIGHT_MAX, height));
        }

        // Depth validation
        int depth = request.getDepth();
        if (depth < UPPER_DEPTH_MIN || depth > UPPER_DEPTH_MAX) {
            errors.add(String.format(MSG_UPPER_DEPTH, UPPER_DEPTH_MIN, UPPER_DEPTH_MAX, depth));
        }

        // Shelf quantity validation (only for FIXED_SHELVES)
        if (corner.getMechanism() == CornerMechanismTypeEnum.FIXED_SHELVES) {
            Integer shelfQty = corner.getShelfQuantity();
            if (shelfQty == null || shelfQty < UPPER_SHELF_MIN || shelfQty > UPPER_SHELF_MAX) {
                errors.add(String.format(MSG_UPPER_SHELF, UPPER_SHELF_MIN, UPPER_SHELF_MAX, shelfQty));
            }
        }
    }

    private void validateMechanism(CornerCabinetRequest corner, List<String> errors) {
        CornerMechanismTypeEnum mechanism = corner.getMechanism();

        if (mechanism == null) {
            errors.add(MSG_MECHANISM_NULL);
            return;
        }

        // Check if mechanism is allowed for upper cabinet
        if (corner.isUpperCabinet() && !mechanism.isAllowedForUpperCabinet()) {
            errors.add(String.format(MSG_MECHANISM_NOT_ALLOWED, mechanism, mechanism));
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
