package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

/**
 * Preparer for BASE_TWO_DOOR kitchen cabinet.
 */
@Service
public class BaseTwoDoorsKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        return FrontTypeEnum.TWO_DOORS;
    }
}
