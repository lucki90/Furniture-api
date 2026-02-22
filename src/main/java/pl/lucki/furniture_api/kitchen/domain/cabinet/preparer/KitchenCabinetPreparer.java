package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

public interface KitchenCabinetPreparer {

    CabinetRequest prepare(CabinetRequest cabinetRequest);
}
