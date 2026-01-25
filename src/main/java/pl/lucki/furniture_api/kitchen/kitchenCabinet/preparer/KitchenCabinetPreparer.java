package pl.lucki.furniture_api.kitchen.kitchenCabinet.preparer;

import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;

public interface KitchenCabinetPreparer {

  CabinetRequest prepare(CabinetRequest cabinetRequest);
}
