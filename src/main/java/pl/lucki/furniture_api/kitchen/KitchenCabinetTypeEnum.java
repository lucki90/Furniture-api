package pl.lucki.furniture_api.kitchen;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.lucki.furniture_api.kitchen.baseOneDoor.BaseOneDoorKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.baseOneDoor.BaseOneDoorKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.baseTwoDoors.BaseTwoDoorsKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.baseTwoDoors.BaseTwoDoorsKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.preparer.KitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.validator.KitchenCabinetValidator;

@AllArgsConstructor
@Getter
public enum KitchenCabinetTypeEnum {
  BASE_ONE_DOOR(new BaseOneDoorKitchenCabinetPreparer(), new BaseOneDoorKitchenCabinetValidator()),
  BASE_TWO_DOOR(new BaseTwoDoorsKitchenCabinetPreparer(), new BaseTwoDoorsKitchenCabinetValidator())
  ;

  private final KitchenCabinetPreparer preparer;
  private final KitchenCabinetValidator validator;
}
