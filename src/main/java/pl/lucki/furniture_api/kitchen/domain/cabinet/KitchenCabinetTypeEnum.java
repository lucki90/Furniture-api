package pl.lucki.furniture_api.kitchen.domain.cabinet;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseOneDoorKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseTwoDoorsKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.KitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseOneDoorKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseTwoDoorsKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.KitchenCabinetValidator;

@AllArgsConstructor
@Getter
public enum KitchenCabinetTypeEnum {
  BASE_ONE_DOOR(new BaseOneDoorKitchenCabinetPreparer(), new BaseOneDoorKitchenCabinetValidator()),
  BASE_TWO_DOOR(new BaseTwoDoorsKitchenCabinetPreparer(), new BaseTwoDoorsKitchenCabinetValidator());

  private final KitchenCabinetPreparer preparer;
  private final KitchenCabinetValidator validator;
}
