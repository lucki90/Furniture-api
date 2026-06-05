package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerHandleTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerSystemLineEnum;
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
 * <p><b>Type B (Blind/Rectangular)</b> — mechanisms: BLIND_CORNER, MAGIC_CORNER_COMFORT, MAGIC_CORNER_STANDARD,
 * LE_MANS_I, LE_MANS_II:</p>
 * <ul>
 *   <li>Only base cabinet (upper not allowed)</li>
 *   <li>widthA only: 800–1200mm</li>
 *   <li>depth: 510mm (forced by preparer)</li>
 *   <li>height: 680–760mm</li>
 *   <li>frontUchylnyWidthMm: 350–600mm (required; per-system minimum via line Y-min)</li>
 *   <li>Shelf quantity: 0–2 for BLIND_CORNER, 0 for Magic Corner / Le Mans</li>
 *   <li>Per-system: Le Mans angle ≥ 85° &amp; front 16–19mm; Magic Comfort ≤ 90°; Magic Standard ≤ 75°</li>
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

    // Type B constraints (dolny ślepy narożnik)
    private static final int TYPE_B_WIDTH_MIN = 800;
    private static final int TYPE_B_WIDTH_MAX = 1200;
    private static final int TYPE_B_FRONT_UCHYLNY_MIN = 400;
    private static final int TYPE_B_FRONT_UCHYLNY_MAX = 600;
    private static final int TYPE_B_SHELF_MAX = 2;

    // Type B Upper constraints (wiszący ślepy narożnik, tylko BLIND_CORNER) — książka Wasiak v.2.3,
    // sekcja "Szafka górna narożna ślepa": węższa, wyższa i płytsza od dolnej.
    // Decyzje użytkownika 2026-06-02: głębokość/szerokość/wysokość jak w książce; półki 0–4
    // (książka 2–4, ale dopuszczamy też 0 — np. pusta szafka); front uchylny min 296mm.
    private static final int UPPER_BLIND_WIDTH_MIN = 660;
    private static final int UPPER_BLIND_WIDTH_MAX = 960;
    private static final int UPPER_BLIND_HEIGHT_MIN = 300;
    private static final int UPPER_BLIND_HEIGHT_MAX = 1200;
    private static final int UPPER_BLIND_DEPTH = 320;
    private static final int UPPER_BLIND_SHELF_MAX = 4;
    private static final int UPPER_BLIND_FRONT_UCHYLNY_MIN = 296;
    // Domyślna grubość frontu (mm) gdy materialRequest nieustawiony — używana jako dolny próg blendy bez uchwytu.
    private static final int DEFAULT_FRONT_THICKNESS_MM = 18;

    // Per-system Type B constraints (manufacturer reference §12)
    private static final int LE_MANS_MIN_ANGLE_DEG = 85;
    private static final int LE_MANS_FRONT_THICKNESS_MIN_MM = 16;
    private static final int LE_MANS_FRONT_THICKNESS_MAX_MM = 19;
    private static final int MAGIC_COMFORT_MAX_ANGLE_DEG = 90;
    private static final int MAGIC_STANDARD_MAX_ANGLE_DEG = 75;
    private static final int MAGIC_COMFORT_MIN_FRONT_MM = 446;
    private static final int MAGIC_STANDARD_MIN_FRONT_MM = 396;
    // TODO(iter6): Magic Corner Standard z frontem 600mm wymaga szafki ≥ 730mm — potwierdzić semantykę
    //   "min. 730 dla frontu 600mm" (doc §15.2). Obecnie: miękkie ostrzeżenie na froncie (FE computed signal),
    //   backend nie blokuje twardo (decyzja użytkownika Q4).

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
    private static final String MSG_UPPER_BLIND_DEPTH = "Upper blind corner depth must be %d mm|depth=%s";

    private static final String MSG_LE_MANS_ANGLE = "Le Mans requires opening angle of at least %d degrees|openingAngleDeg=%s";
    private static final String MSG_LE_MANS_THICKNESS = "Le Mans front thickness must be between %d and %d mm|frontThicknessMm=%s";
    private static final String MSG_MAGIC_ANGLE_MAX = "%s opening angle must be at most %d degrees|openingAngleDeg=%s";
    private static final String MSG_MAGIC_LINE_NOT_ALLOWED = "%s line is not available for %s|systemLine=%s";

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

        // Type B as upper cabinet: tylko ślepy narożnik (BLIND_CORNER) — konstrukcja jest analogiczna do dolnej,
        // ale ma własną książkową geometrię (węższa/wyższa/płytsza). Wewnętrzne mechanizmy wysuwne
        // (Magic Corner, Le Mans) nie mają wariantu wiszącego, więc nadal są odrzucane.
        boolean upperBlind = corner.isUpperCabinet() && mechanism == CornerMechanismTypeEnum.BLIND_CORNER;
        if (corner.isUpperCabinet() && mechanism != CornerMechanismTypeEnum.BLIND_CORNER) {
            errors.add(String.format(MSG_TYPE_B_UPPER_NOT_ALLOWED, mechanism));
        }

        // Width A only (no widthB for Type B). Wiszący ślepy narożnik ma węższy zakres książkowy (660–960mm).
        int widthA = corner.getWidthA();
        int widthMin = upperBlind ? UPPER_BLIND_WIDTH_MIN : TYPE_B_WIDTH_MIN;
        int widthMax = upperBlind ? UPPER_BLIND_WIDTH_MAX : TYPE_B_WIDTH_MAX;
        if (widthA < widthMin || widthA > widthMax) {
            errors.add(String.format(MSG_TYPE_B_WIDTH_A, widthMin, widthMax, widthA));
        }

        // Height — dolny: zakres szafki dolnej (680–760); wiszący ślepy: zakres książkowy 300–1200mm.
        int height = request.getHeight();
        int heightMin = upperBlind ? UPPER_BLIND_HEIGHT_MIN : BASE_HEIGHT_MIN;
        int heightMax = upperBlind ? UPPER_BLIND_HEIGHT_MAX : BASE_HEIGHT_MAX;
        if (height < heightMin || height > heightMax) {
            errors.add(String.format(MSG_BASE_HEIGHT, heightMin, heightMax, height));
        }

        // Depth — wiszący ślepy narożnik ma stałą głębokość 320mm (książka); dolny 510mm jest wymuszony przez
        // preparer i nie podlega walidacji tutaj.
        if (upperBlind && request.getDepth() != UPPER_BLIND_DEPTH) {
            errors.add(String.format(MSG_UPPER_BLIND_DEPTH, UPPER_BLIND_DEPTH, request.getDepth()));
        }

        // frontUchylnyWidthMm (required for Type B). The minimum depends on the system/line:
        // Magic Corner uses the Y-min of the selected line (or the system default), others use 400mm
        // (a wiszący ślepy narożnik — 296mm wg książki).
        int effectiveFrontMin = upperBlind ? UPPER_BLIND_FRONT_UCHYLNY_MIN : effectiveFrontMinWidth(corner, mechanism);
        Integer frontUchylnyWidthMm = corner.getFrontUchylnyWidthMm();
        if (frontUchylnyWidthMm == null || frontUchylnyWidthMm < effectiveFrontMin
                || frontUchylnyWidthMm > TYPE_B_FRONT_UCHYLNY_MAX) {
            errors.add(String.format(MSG_TYPE_B_FRONT_UCHYLNY, effectiveFrontMin,
                    TYPE_B_FRONT_UCHYLNY_MAX, frontUchylnyWidthMm));
        }

        // Blenda narożna (FS1, widoczna część) — próg minimalny wg książki: z uchwytem przykręcanym 50mm,
        // bez wystającego uchwytu co najmniej grubość frontu (18–20mm). Dotyczy tak samo dolnych i górnych.
        Integer blindPanelVisibleWidthMm = corner.getBlindPanelVisibleWidthMm();
        if (blindPanelVisibleWidthMm != null) {
            CornerHandleTypeEnum handleType = corner.getCornerHandleType() != null
                    ? corner.getCornerHandleType()
                    : CornerHandleTypeEnum.SCREWED;
            Integer frontThickness = resolveFrontThicknessMm(request, corner);
            int frontThicknessFloor = frontThickness != null ? frontThickness : DEFAULT_FRONT_THICKNESS_MM;
            int minVisibleWidth = Math.max(handleType.getFillerWidthMm(), frontThicknessFloor);
            if (blindPanelVisibleWidthMm < minVisibleWidth || blindPanelVisibleWidthMm > 600) {
                errors.add(String.format(MSG_TYPE_B_BLIND_PANEL_VISIBLE, minVisibleWidth, blindPanelVisibleWidthMm));
            }
        }

        // Shelf quantity: only BLIND_CORNER supports shelves — dolny 0–2, wiszący 0–4 (książka).
        if (mechanism == CornerMechanismTypeEnum.BLIND_CORNER) {
            int shelfMax = upperBlind ? UPPER_BLIND_SHELF_MAX : TYPE_B_SHELF_MAX;
            Integer shelfQty = corner.getShelfQuantity();
            if (shelfQty == null || shelfQty < 0 || shelfQty > shelfMax) {
                errors.add(String.format(MSG_TYPE_B_SHELF, shelfMax, shelfQty));
            }
        }
        // Magic Corner and Le Mans: 0 shelves always (set by preparer, no validation needed)

        // Per-system hard constraints (opening angle, front thickness, allowed line) — manufacturer reference §12
        validateTypeBSystem(request, corner, mechanism, errors);
    }

    /**
     * Resolves the minimum active-front width for a Type B system. Magic Corner uses the Y-min of the selected line
     * (or the system default when no line is chosen); Le Mans and blind corner use the generic 400mm minimum.
     */
    private int effectiveFrontMinWidth(CornerCabinetRequest corner, CornerMechanismTypeEnum mechanism) {
        if (mechanism.isMagicCorner()) {
            CornerSystemLineEnum line = corner.getSystemLine();
            if (line != null) {
                return line.getMinFrontWidthMm();
            }
            return mechanism == CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT
                    ? MAGIC_COMFORT_MIN_FRONT_MM
                    : MAGIC_STANDARD_MIN_FRONT_MM;
        }
        return TYPE_B_FRONT_UCHYLNY_MIN;
    }

    /**
     * Per-system hard validation for Type B corner mechanisms (Le Mans, Magic Corner Comfort/Standard).
     * The "min. 730 dla frontu 600mm" Magic Standard case is intentionally a soft (front-end) warning only.
     */
    private void validateTypeBSystem(CabinetRequest request, CornerCabinetRequest corner,
            CornerMechanismTypeEnum mechanism, List<String> errors) {
        Integer angle = corner.getOpeningAngleDeg();
        CornerSystemLineEnum line = corner.getSystemLine();

        if (mechanism.isLeMans()) {
            if (angle != null && angle < LE_MANS_MIN_ANGLE_DEG) {
                errors.add(String.format(MSG_LE_MANS_ANGLE, LE_MANS_MIN_ANGLE_DEG, angle));
            }
            // Authoritative front thickness is the physical front board used for the BOM (materialRequest),
            // not the corner system metadata field — Le Mans front must be 16–19 mm. See manufacturer reference §12.
            Integer thickness = resolveFrontThicknessMm(request, corner);
            if (thickness != null
                    && (thickness < LE_MANS_FRONT_THICKNESS_MIN_MM || thickness > LE_MANS_FRONT_THICKNESS_MAX_MM)) {
                errors.add(String.format(MSG_LE_MANS_THICKNESS, LE_MANS_FRONT_THICKNESS_MIN_MM,
                        LE_MANS_FRONT_THICKNESS_MAX_MM, thickness));
            }
        } else if (mechanism == CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT) {
            if (angle != null && angle > MAGIC_COMFORT_MAX_ANGLE_DEG) {
                errors.add(String.format(MSG_MAGIC_ANGLE_MAX, mechanism, MAGIC_COMFORT_MAX_ANGLE_DEG, angle));
            }
            // Comfort line starts at 450 — LINE_400 is not part of the Comfort grid.
            if (line == CornerSystemLineEnum.LINE_400) {
                errors.add(String.format(MSG_MAGIC_LINE_NOT_ALLOWED, line, mechanism, line));
            }
        } else if (mechanism == CornerMechanismTypeEnum.MAGIC_CORNER_STANDARD
                && angle != null && angle > MAGIC_STANDARD_MAX_ANGLE_DEG) {
            errors.add(String.format(MSG_MAGIC_ANGLE_MAX, mechanism, MAGIC_STANDARD_MAX_ANGLE_DEG, angle));
            // LINE_600 for Standard ("min. 730") is a soft FE warning, not a hard error — see TODO above.
        }
    }

    /**
     * Resolves the physical front thickness used for system constraints (e.g. Le Mans 16–19 mm).
     * The authoritative source is the front board that actually goes into the BOM
     * ({@code materialRequest.frontBoardThickness}); the corner system metadata field is used only as a
     * fallback when the material request is missing (e.g. unit tests that omit it).
     */
    private Integer resolveFrontThicknessMm(CabinetRequest request, CornerCabinetRequest corner) {
        if (request.getMaterialRequest() != null && request.getMaterialRequest().getFrontBoardThickness() > 0) {
            return request.getMaterialRequest().getFrontBoardThickness();
        }
        return corner.getFrontThicknessMm();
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
