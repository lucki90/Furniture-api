package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;

/**
 * Preparer for UPPER_ONE_DOOR kitchen cabinet (hanging, no plinth, no countertop). Supports lift-up (UPWARDS front
 * type) when the user selects it. frontExtended is preserved from the request — not overwritten.
 */
@Service
public class UpperOneDoorKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

    @Override
    protected boolean isCoveredWithCounterTop() {
        return false;
    }

    @Override
    protected boolean isHanging() {
        return true;
    }

    @Override
    protected boolean isHangingOnRail() {
        return true;
    }

    @Override
    protected boolean standingOnFeet() {
        return false;
    }

    @Override
    protected CabinetTypeEnum determineCabinetType(CabinetRequest req) {
        return CabinetTypeEnum.STANDARD;    // upper cabinets never have bottomWreathOnFloor
    }

    /**
     * frontExtended value comes from the request — do not overwrite.
     */
    @Override
    protected void applyFrontExtended(CabinetRequest req) {
        // Intentionally empty: keep frontExtended value provided by request.
    }

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        return req.isLiftUp() ? FrontTypeEnum.UPWARDS : FrontTypeEnum.ONE_DOOR;
    }
}
