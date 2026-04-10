package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;

/**
 * Preparer for UPPER_OPEN_SHELF kitchen cabinet (hanging, no plinth, no countertop, no front).
 */
@Service
public class UpperOpenShelfKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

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

    // applyFrontExtended: uses default → sets false (open shelf has no lift-up)

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        return FrontTypeEnum.OPEN;
    }
}
