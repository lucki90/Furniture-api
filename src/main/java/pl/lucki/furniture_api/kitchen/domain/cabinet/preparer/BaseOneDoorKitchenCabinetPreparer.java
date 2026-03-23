package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

/**
 * Preparer for BASE_ONE_DOOR kitchen cabinet.
 * User provides corpus height directly (plinth and countertop added by the service).
 */
@Service
public class BaseOneDoorKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        return FrontTypeEnum.ONE_DOOR;
    }
}
