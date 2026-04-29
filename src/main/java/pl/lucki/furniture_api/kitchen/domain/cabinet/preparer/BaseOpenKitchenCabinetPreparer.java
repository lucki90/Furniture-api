package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

/**
 * Preparer for BASE_OPEN kitchen cabinet. Standard base corpus with shelves and no front.
 */
@Service
public class BaseOpenKitchenCabinetPreparer extends AbstractKitchenCabinetPreparer {

    @Override
    protected FrontTypeEnum determineFrontType(CabinetRequest req) {
        return FrontTypeEnum.OPEN;
    }
}
