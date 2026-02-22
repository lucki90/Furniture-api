package pl.lucki.furniture_api.kitchen.domain.cabinet;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseOneDoorKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseTwoDoorsKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseWithDrawersKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.CornerCabinetKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.KitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.TallCabinetKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseOneDoorKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseTwoDoorsKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseWithDrawersKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.CornerCabinetKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.KitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.TallCabinetKitchenCabinetValidator;

@AllArgsConstructor
@Getter
public enum KitchenCabinetTypeEnum {
    BASE_ONE_DOOR(new BaseOneDoorKitchenCabinetPreparer(), new BaseOneDoorKitchenCabinetValidator()),
    BASE_TWO_DOOR(new BaseTwoDoorsKitchenCabinetPreparer(), new BaseTwoDoorsKitchenCabinetValidator()),
    BASE_WITH_DRAWERS(new BaseWithDrawersKitchenCabinetPreparer(), new BaseWithDrawersKitchenCabinetValidator()),
    TALL_CABINET(new TallCabinetKitchenCabinetPreparer(), new TallCabinetKitchenCabinetValidator()),
    CORNER_CABINET(new CornerCabinetKitchenCabinetPreparer(), new CornerCabinetKitchenCabinetValidator());

    private final KitchenCabinetPreparer preparer;
    private final KitchenCabinetValidator validator;
}
