package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerFrontDetail;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;

/**
 * Validator for BASE_WITH_DRAWERS kitchen cabinet (H:680–760, W:300–1200, D:500–560). Validates drawer quantity (2–6),
 * drawer model presence and drawer layout-specific constraints in addition to dimensions. Width range aligned with book
 * "Jak zrobić meble kuchenne na wymiar" T. Wasiak v.2.3 str. 43 (300–1200mm).
 */
@Component
public class BaseWithDrawersKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    private static final int DRAWER_Q_MIN = 2;
    private static final int DRAWER_Q_MAX = 6;
    private static final int CUSTOM_MIN_FRONT_HEIGHT_MM = 60;
    private static final int CUSTOM_MAX_FRONT_HEIGHT_MM = 700;
    /**
     * Mixed-low-top wymaga zostawienia ≥80mm na wysokie szuflady (każda) po odjęciu niskiej 141mm.
     */
    private static final int MIXED_HIGH_MIN_HEIGHT_MM = 80;

    private static final String MSG_DRAWER_Q = "Drawer quantity must be between %d and %d|drawerQuantity=%s";
    private static final String MSG_DRAWER_MODEL_NULL = "Drawer model must be specified|drawerModel=null";
    private static final String MSG_DRAWER_REQUEST_NULL = "Drawer request must not be null|drawerRequest=null";
    private static final String MSG_CUSTOM_HEIGHTS_NULL = "CUSTOM layout requires drawerFrontDetails|drawerFrontDetails=null";
    private static final String MSG_CUSTOM_HEIGHTS_COUNT =
            "CUSTOM layout: drawerFrontDetails count must match drawerQuantity|expected=%d, actual=%d";
    private static final String MSG_CUSTOM_HEIGHT_NULL = "CUSTOM layout: every drawerFrontDetail must have height|index=%d";
    private static final String MSG_CUSTOM_HEIGHT_RANGE =
            "CUSTOM layout: front height must be between %d and %d mm|index=%d, height=%d";
    private static final String MSG_MIXED_QTY_MIN =
            "MIXED_LOW_TOP layout requires at least 2 drawers (1 narrow + at least 1 tall)|drawerQuantity=%d";
    private static final String MSG_MIXED_TOO_SHORT =
            "MIXED_LOW_TOP: cabinet too short, tall drawers would be < %dmm each|cabinetHeight=%d, drawerQuantity=%d";

    @Override
    protected int getHeightMin() {
        return 680;
    }

    @Override
    protected int getHeightMax() {
        return 760;
    }

    @Override
    protected int getWidthMin() {
        return 300;
    }

    @Override
    protected int getWidthMax() {
        return 1200;
    }

    @Override
    protected int getDepthMin() {
        return 500;
    }

    @Override
    protected int getDepthMax() {
        return 560;
    }

    @Override
    protected boolean hasVarnishedFrontValidation() {
        return true;
    }

    @Override
    protected void additionalValidations(CabinetRequest request, List<String> errors) {
        DrawerRequest drawer = request.getDrawerRequest();
        if (drawer == null) {
            errors.add(MSG_DRAWER_REQUEST_NULL);
            return;
        }
        if (drawer.getDrawerModel() == null) {
            errors.add(MSG_DRAWER_MODEL_NULL);
        }
        int qty = drawer.getDrawerQuantity();
        if (qty < DRAWER_Q_MIN || qty > DRAWER_Q_MAX) {
            errors.add(String.format(MSG_DRAWER_Q, DRAWER_Q_MIN, DRAWER_Q_MAX, qty));
        }
        validateLayoutSpecific(request, drawer, qty, errors);
    }

    private void validateLayoutSpecific(CabinetRequest request, DrawerRequest drawer, int qty, List<String> errors) {
        DrawerLayoutTypeEnum layout = request.getDrawerLayoutType();
        if (layout == null) {
            return; // EQUAL implicit — no extra checks
        }
        switch (layout) {
            case CUSTOM -> validateCustomHeights(drawer, qty, errors);
            case MIXED_LOW_TOP -> validateMixedLowTop(request, qty, errors);
            case EQUAL -> {
                // no extra checks
            }
        }
    }

    private void validateCustomHeights(DrawerRequest drawer, int qty, List<String> errors) {
        List<DrawerFrontDetail> heights = drawer.getDrawerFrontDetails();
        if (heights == null || heights.isEmpty()) {
            errors.add(MSG_CUSTOM_HEIGHTS_NULL);
            return;
        }
        if (heights.size() != qty) {
            errors.add(String.format(MSG_CUSTOM_HEIGHTS_COUNT, qty, heights.size()));
            return;
        }
        for (int i = 0; i < heights.size(); i++) {
            DrawerFrontDetail d = heights.get(i);
            if (d == null || d.getHeight() == null) {
                errors.add(String.format(MSG_CUSTOM_HEIGHT_NULL, i));
                continue;
            }
            int h = d.getHeight();
            if (h < CUSTOM_MIN_FRONT_HEIGHT_MM || h > CUSTOM_MAX_FRONT_HEIGHT_MM) {
                errors.add(String.format(MSG_CUSTOM_HEIGHT_RANGE,
                        CUSTOM_MIN_FRONT_HEIGHT_MM, CUSTOM_MAX_FRONT_HEIGHT_MM, i, h));
            }
        }
    }

    private void validateMixedLowTop(CabinetRequest request, int qty, List<String> errors) {
        if (qty < 2) {
            errors.add(String.format(MSG_MIXED_QTY_MIN, qty));
            return;
        }
        // Quick sanity check: assume defaults (spaceWreathFront=3, horizSpace=3, lowExternal=141)
        // High external = (H - 6 - (qty-1)*3 - 141) / (qty-1)
        int totalSpaces = 6 + (qty - 1) * 3;
        int totalExternal = request.getHeight() - totalSpaces;
        int highExternal = (totalExternal - 141) / (qty - 1);
        if (highExternal < MIXED_HIGH_MIN_HEIGHT_MM) {
            errors.add(String.format(MSG_MIXED_TOO_SHORT, MIXED_HIGH_MIN_HEIGHT_MM, request.getHeight(), qty));
        }
    }
}
