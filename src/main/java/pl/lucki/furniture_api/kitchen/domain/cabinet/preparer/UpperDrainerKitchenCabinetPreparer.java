package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrainerFrontTypeEnum;

/**
 * Preparer for UPPER_DRAINER kitchen cabinet (dish drainer cabinet).
 *
 * <p>Wall cabinet mounted on rail over the sink. Corpus: 2 sides + top wreath + HDF back panel.
 * No bottom wreath — open bottom for water to drip through. No adjustable shelves — the drainer system replaces them.
 * Front: OPEN (most common), ONE_DOOR or TWO_DOORS (premium variant).</p>
 */
@Service
public class UpperDrainerKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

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
        return CabinetTypeEnum.DRAINER;
    }

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        DrainerFrontTypeEnum drainerFront = req.getDrainerFrontType();
        if (drainerFront == null) {
            return FrontTypeEnum.OPEN;
        }
        return switch (drainerFront) {
            case ONE_DOOR -> FrontTypeEnum.ONE_DOOR;
            case TWO_DOORS -> FrontTypeEnum.TWO_DOORS;
            default -> FrontTypeEnum.OPEN;
        };
    }

    @Override
    protected void additionalPreparations(CabinetRequest req) {
        req.setShelfQuantity(0); // No adjustable shelves — drainer system replaces them
    }
}
