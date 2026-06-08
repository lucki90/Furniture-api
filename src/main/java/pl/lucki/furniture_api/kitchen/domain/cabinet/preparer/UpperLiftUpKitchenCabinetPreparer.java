package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;

/**
 * Preparer for the dedicated UPPER_LIFT_UP hanging cabinet.
 *
 * <p>V1 intentionally reuses the existing UPWARDS / gas-lift flow, but exposes it as a first-class cabinet type
 * instead of a checkbox on UPPER_ONE_DOOR.</p>
 */
@Service
public class UpperLiftUpKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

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
        return CabinetTypeEnum.STANDARD;
    }

    @Override
    protected void applyFrontExtended(CabinetRequest req) {
        // Keep the request value as-is.
    }

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        return FrontTypeEnum.UPWARDS;
    }
}
