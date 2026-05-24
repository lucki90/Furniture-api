package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoVariantEnum;

/**
 * Validator for BASE_CARGO kitchen cabinet.
 */
@Component
public class BaseCargoKitchenCabinetValidator extends AbstractKitchenCabinetValidator {

    private static final int DRAWER_Q_MIN = 2;
    private static final int DRAWER_Q_MAX = 3;
    // Depth ranges per variant (book str. 46-47):
    // MECHANISM requires min 510mm (Blum cargo mechanism physical constraint)
    // TODO: w przyszłosci rozwazyc wiekszy zakres tolerancji glebokosc np. od 300mm, poniewz czasem kuchnie moga miec np. komin na srodku sciany
    // przez co jest mniej miejsca na glebkosc
    //
    private static final int DEPTH_MECHANISM_MIN = 510;
    private static final int DEPTH_DRAWERS_MIN = 300;
    private static final int DEPTH_MAX_ALL = 560;
    private static final String MSG_DRAWER_REQUEST_NULL = "Drawer request must not be null|drawerRequest=null";
    private static final String MSG_DRAWER_Q = "Drawer quantity must be between %d and %d|drawerQuantity=%s";
    private static final String MSG_DRAWER_MODEL_NULL = "Cargo drawers must specify drawer model|drawerModel=null";
    private static final String MSG_CARGO_BRAND_NULL = "Cargo mechanism must specify brand|cargoBrand=null";
    private static final String MSG_DEPTH_MECHANISM = "Cargo MECHANISM depth must be between 510 and 560mm (Blum mechanism requirement)|depth=%s";
    private static final String MSG_DEPTH_DRAWERS = "Cargo DRAWERS depth must be between 300 and 560mm|depth=%s";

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
        return 150;
    }

    @Override
    protected int getWidthMax() {
        return 600;
    }

    @Override
    protected int getDepthMin() {
        // permissive base — per-variant validation in additionalValidations
        return DEPTH_DRAWERS_MIN;
    }

    @Override
    protected int getDepthMax() {
        return DEPTH_MAX_ALL;
    }

    @Override
    protected boolean hasVarnishedFrontValidation() {
        return true;
    }

    @Override
    protected void additionalValidations(CabinetRequest request, List<String> errors) {
        CargoVariantEnum variant = request.getCargoVariant() != null
                ? request.getCargoVariant()
                : CargoVariantEnum.MECHANISM;

        int depth = request.getDepth();
        if (variant == CargoVariantEnum.MECHANISM) {
            if (depth < DEPTH_MECHANISM_MIN || depth > DEPTH_MAX_ALL) {
                errors.add(String.format(MSG_DEPTH_MECHANISM, depth));
            }
        } else {
            if (depth < DEPTH_DRAWERS_MIN || depth > DEPTH_MAX_ALL) {
                errors.add(String.format(MSG_DEPTH_DRAWERS, depth));
            }
        }

        DrawerRequest drawer = request.getDrawerRequest();
        if (drawer == null) {
            errors.add(MSG_DRAWER_REQUEST_NULL);
        } else {
            int qty = drawer.getDrawerQuantity();
            if (qty < DRAWER_Q_MIN || qty > DRAWER_Q_MAX) {
                errors.add(String.format(MSG_DRAWER_Q, DRAWER_Q_MIN, DRAWER_Q_MAX, qty));
            }
        }

        if (variant == CargoVariantEnum.MECHANISM) {
            if (request.getCargoBrand() == null) {
                errors.add(MSG_CARGO_BRAND_NULL);
            }
            return;
        }

        if (drawer != null && drawer.getDrawerModel() == null) {
            errors.add(MSG_DRAWER_MODEL_NULL);
        }
    }
}
