package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;

/**
 * Validator for BASE_WITH_DRAWERS kitchen cabinet (H:680–760, W:300–600, D:500–560). Validates drawer quantity (2–6)
 * and drawer model presence in addition to dimensions.
 */
@Component
public class BaseWithDrawersKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    private static final int DRAWER_Q_MIN = 2;
    private static final int DRAWER_Q_MAX = 6;
    private static final String MSG_DRAWER_Q = "Drawer quantity must be between %d and %d|drawerQuantity=%s";
    private static final String MSG_DRAWER_MODEL_NULL = "Drawer model must be specified|drawerModel=null";
    private static final String MSG_DRAWER_REQUEST_NULL = "Drawer request must not be null|drawerRequest=null";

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
        return 600;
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
    }
}
