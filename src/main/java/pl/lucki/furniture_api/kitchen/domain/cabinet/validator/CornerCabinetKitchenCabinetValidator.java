package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerHandleTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for corner kitchen cabinet (szafka narożna).
 *
 * <p>Routes validation to Type A (L-shaped) or Type B (blind/rectangular)
 * based on the selected mechanism.</p>
 *
 * <p><b>Type A (L-shaped)</b> — mechanisms: FIXED_SHELVES, NONE, CAROUSEL_270, CAROUSEL_360:</p>
 * <ul>
 *   <li>Base cabinet: widthA/widthB 600–1200mm, depth 510mm, height 680–760mm</li>
 *   <li>Upper cabinet: widthA/widthB 600–900mm, depth 300–350mm, height 600–900mm</li>
 *   <li>Shelf quantity: 0–4 for base, 0–3 for upper (only with FIXED_SHELVES)</li>
 * </ul>
 *
 * <p><b>Type B (Blind/Rectangular)</b> — mechanisms: BLIND_CORNER, MAGIC_CORNER, LE_MANS:</p>
 * <ul>
 *   <li>Only base cabinet (upper not allowed)</li>
 *   <li>widthA only: 800–1200mm</li>
 *   <li>depth: 510mm (forced by preparer)</li>
 *   <li>height: 680–760mm</li>
 *   <li>frontUchylnyWidthMm: 400–600mm (required)</li>
 *   <li>Shelf quantity: 0–2 for BLIND_CORNER, 0 for MAGIC_CORNER/LE_MANS</li>
 * </ul>
 */
@Component
public class CornerCabinetKitchenCabinetValidator implements KitchenCabinetValidator {

    // Type A Base constraints
    // Książka Wasiak v.2.3 str. 47 (sekcja 11) — szafka symetryczna 860×860; str. 171–173 (sekcja 7)
    // — asymetryczna z F1/F2 (przykład miejsce 928×780 → widthA=878, widthB=730).
    // Zakres 600–1200mm pokrywa standardowe asymetryczne narożniki.
    private static final int BASE_WIDTH_MIN = 600;
    private static final int BASE_WIDTH_MAX = 1200;
    private static final int BASE_HEIGHT_MIN = 680;
    private static final int BASE_HEIGHT_MAX = 760;
    private static final int BASE_SHELF_MAX = 4;

    // Type A Upper constraints
    private static final int UPPER_WIDTH_MIN = 600;
    private static final int UPPER_WIDTH_MAX = 900;
    private static final int UPPER_HEIGHT_MIN = 600;
    private static final int UPPER_HEIGHT_MAX = 900;
    private static final int UPPER_DEPTH_MIN = 300;
    private static final int UPPER_DEPTH_MAX = 350;
    private static final int UPPER_SHELF_MAX = 3;

    // Type B constraints
    private static final int TYPE_B_WIDTH_MIN = 800;
    private static final int TYPE_B_WIDTH_MAX = 1200;
    private static final int TYPE_B_FRONT_UCHYLNY_MIN = 400;
    private static final int TYPE_B_FRONT_UCHYLNY_MAX = 600;
    private static final int TYPE_B_SHELF_MAX = 2;

    // Common

    // Error messages
    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String CORNER_REQ_NULL = "Corner cabinet requires corner configuration|cornerRequest=null";
    private static final String MSG_MECHANISM_NULL = "Corner mechanism type is required|mechanism=null";

    private static final String MSG_BASE_WIDTH_A_RANGE = "Base cabinet width A must be between %d and %d mm|widthA=%s";
    private static final String MSG_BASE_WIDTH_B_RANGE = "Base cabinet width B must be between %d and %d mm|widthB=%s";
    private static final String MSG_BASE_HEIGHT = "Base cabinet height must be between %d and %d mm|height=%s";
    private static final String MSG_BASE_SHELF = "Base cabinet shelf quantity must be between 0 and %d|shelfQuantity=%s";

    private static final String MSG_UPPER_WIDTH_A_RANGE = "Upper cabinet width A must be between %d and %d mm|widthA=%s";
    private static final String MSG_UPPER_WIDTH_B_RANGE = "Upper cabinet width B must be between %d and %d mm|widthB=%s";
    private static final String MSG_UPPER_HEIGHT = "Upper cabinet height must be between %d and %d mm|height=%s";
    private static final String MSG_UPPER_DEPTH = "Upper cabinet depth must be between %d and %d mm|depth=%s";
    private static final String MSG_UPPER_SHELF = "Upper cabinet shelf quantity must be between 0 and %d|shelfQuantity=%s";

    private static final String MSG_MECHANISM_NOT_ALLOWED = "Mechanism %s is not allowed for upper cabinet|mechanism=%s";

    private static final String MSG_TYPE_B_WIDTH_A = "Blind corner width A must be between %d and %d mm|widthA=%s";
    private static final String MSG_TYPE_B_UPPER_NOT_ALLOWED = "Blind corner cabinet cannot be used as upper cabinet|mechanism=%s";
    private static final String MSG_TYPE_B_FRONT_UCHYLNY = "Front uchylny width must be between %d and %d mm|frontUchylnyWidthMm=%s";
    private static final String MSG_TYPE_B_BLIND_PANEL_VISIBLE =
            "Blind panel visible width must be between %d and 600 mm|blindPanelVisibleWidthMm=%s";
    private static final String MSG_TYPE_B_SHELF = "Blind corner shelf quantity must be between 0 and %d|shelfQuantity=%s";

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

        CornerMechanismTypeEnum mechanism = cornerRequest.getMechanism();
        if (mechanism == null) {
            errors.add(MSG_MECHANISM_NULL);
            throw new KitchenServiceValidationException(errors);
        }

        // Route to Type A or Type B validation
        if (mechanism.isBlindType()) {
            validateTypeB(request, cornerRequest, mechanism, errors);
        } else if (cornerRequest.isUpperCabinet()) {
            validateTypeAUpperCabinet(request, cornerRequest, mechanism, errors);
        } else {
            validateTypeABaseCabinet(request, cornerRequest, mechanism, errors);
        }

        validateVarnishedFront(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }

    // ==================== TYPE A (L-SHAPED) ====================

    private void validateTypeABaseCabinet(CabinetRequest request, CornerCabinetRequest corner,
            CornerMechanismTypeEnum mechanism, List<String> errors) {

        // Width A
        int widthA = corner.getWidthA();
        if (widthA < BASE_WIDTH_MIN || widthA > BASE_WIDTH_MAX) {
            errors.add(String.format(MSG_BASE_WIDTH_A_RANGE, BASE_WIDTH_MIN, BASE_WIDTH_MAX, widthA));
        }

        // Width B
        int widthB = corner.getWidthB();
        if (widthB < BASE_WIDTH_MIN || widthB > BASE_WIDTH_MAX) {
            errors.add(String.format(MSG_BASE_WIDTH_B_RANGE, BASE_WIDTH_MIN, BASE_WIDTH_MAX, widthB));
        }

        // Height
        int height = request.getHeight();
        if (height < BASE_HEIGHT_MIN || height > BASE_HEIGHT_MAX) {
            errors.add(String.format(MSG_BASE_HEIGHT, BASE_HEIGHT_MIN, BASE_HEIGHT_MAX, height));
        }

        // Shelf quantity (only relevant for FIXED_SHELVES)
        if (mechanism == CornerMechanismTypeEnum.FIXED_SHELVES) {
            Integer shelfQty = corner.getShelfQuantity();
            if (shelfQty == null || shelfQty < 0 || shelfQty > BASE_SHELF_MAX) {
                errors.add(String.format(MSG_BASE_SHELF, BASE_SHELF_MAX, shelfQty));
            }
        }
    }

    private void validateTypeAUpperCabinet(CabinetRequest request, CornerCabinetRequest corner,
            CornerMechanismTypeEnum mechanism, List<String> errors) {

        // Check mechanism is allowed for upper
        if (!mechanism.isAllowedForUpperCabinet()) {
            errors.add(String.format(MSG_MECHANISM_NOT_ALLOWED, mechanism, mechanism));
        }

        // Width A
        int widthA = corner.getWidthA();
        if (widthA < UPPER_WIDTH_MIN || widthA > UPPER_WIDTH_MAX) {
            errors.add(String.format(MSG_UPPER_WIDTH_A_RANGE, UPPER_WIDTH_MIN, UPPER_WIDTH_MAX, widthA));
        }

        // Width B
        int widthB = corner.getWidthB();
        if (widthB < UPPER_WIDTH_MIN || widthB > UPPER_WIDTH_MAX) {
            errors.add(String.format(MSG_UPPER_WIDTH_B_RANGE, UPPER_WIDTH_MIN, UPPER_WIDTH_MAX, widthB));
        }

        // Height
        int height = request.getHeight();
        if (height < UPPER_HEIGHT_MIN || height > UPPER_HEIGHT_MAX) {
            errors.add(String.format(MSG_UPPER_HEIGHT, UPPER_HEIGHT_MIN, UPPER_HEIGHT_MAX, height));
        }

        // Depth
        int depth = request.getDepth();
        if (depth < UPPER_DEPTH_MIN || depth > UPPER_DEPTH_MAX) {
            errors.add(String.format(MSG_UPPER_DEPTH, UPPER_DEPTH_MIN, UPPER_DEPTH_MAX, depth));
        }

        // Shelf quantity (only relevant for FIXED_SHELVES)
        if (mechanism == CornerMechanismTypeEnum.FIXED_SHELVES) {
            Integer shelfQty = corner.getShelfQuantity();
            if (shelfQty == null || shelfQty < 0 || shelfQty > UPPER_SHELF_MAX) {
                errors.add(String.format(MSG_UPPER_SHELF, UPPER_SHELF_MAX, shelfQty));
            }
        }

    }

    // ==================== TYPE B (BLIND/RECTANGULAR) ====================

    private void validateTypeB(CabinetRequest request, CornerCabinetRequest corner,
            CornerMechanismTypeEnum mechanism, List<String> errors) {

        // Type B cannot be upper cabinet
        if (corner.isUpperCabinet()) {
            errors.add(String.format(MSG_TYPE_B_UPPER_NOT_ALLOWED, mechanism));
        }

        // Width A only (no widthB for Type B)
        int widthA = corner.getWidthA();
        if (widthA < TYPE_B_WIDTH_MIN || widthA > TYPE_B_WIDTH_MAX) {
            errors.add(String.format(MSG_TYPE_B_WIDTH_A, TYPE_B_WIDTH_MIN, TYPE_B_WIDTH_MAX, widthA));
        }

        // Height (same range as Type A base)
        int height = request.getHeight();
        if (height < BASE_HEIGHT_MIN || height > BASE_HEIGHT_MAX) {
            errors.add(String.format(MSG_BASE_HEIGHT, BASE_HEIGHT_MIN, BASE_HEIGHT_MAX, height));
        }

        // frontUchylnyWidthMm (required for Type B)
        Integer frontUchylnyWidthMm = corner.getFrontUchylnyWidthMm();
        if (frontUchylnyWidthMm == null || frontUchylnyWidthMm < TYPE_B_FRONT_UCHYLNY_MIN
                || frontUchylnyWidthMm > TYPE_B_FRONT_UCHYLNY_MAX) {
            errors.add(String.format(MSG_TYPE_B_FRONT_UCHYLNY, TYPE_B_FRONT_UCHYLNY_MIN,
                    TYPE_B_FRONT_UCHYLNY_MAX, frontUchylnyWidthMm));
        }

        // Shelf quantity: only BLIND_CORNER supports shelves (0–2)
        Integer blindPanelVisibleWidthMm = corner.getBlindPanelVisibleWidthMm();
        if (blindPanelVisibleWidthMm != null) {
            CornerHandleTypeEnum handleType = corner.getCornerHandleType() != null
                    ? corner.getCornerHandleType()
                    : CornerHandleTypeEnum.SCREWED;
            int minVisibleWidth = handleType.getFillerWidthMm();
            if (blindPanelVisibleWidthMm < minVisibleWidth || blindPanelVisibleWidthMm > 600) {
                errors.add(String.format(MSG_TYPE_B_BLIND_PANEL_VISIBLE, minVisibleWidth, blindPanelVisibleWidthMm));
            }
        }

        if (mechanism == CornerMechanismTypeEnum.BLIND_CORNER) {
            Integer shelfQty = corner.getShelfQuantity();
            if (shelfQty == null || shelfQty < 0 || shelfQty > TYPE_B_SHELF_MAX) {
                errors.add(String.format(MSG_TYPE_B_SHELF, TYPE_B_SHELF_MAX, shelfQty));
            }
        }
        // MAGIC_CORNER and LE_MANS: 0 shelves always (set by preparer, no validation needed)
    }

    // ==================== COMMON ====================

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
