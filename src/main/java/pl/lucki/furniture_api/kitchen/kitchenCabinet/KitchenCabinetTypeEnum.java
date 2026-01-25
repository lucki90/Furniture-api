package pl.lucki.furniture_api.kitchen.kitchenCabinet;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.lucki.furniture_api.kitchen.kitchenCabinet.baseOneDoor.BaseOneDoorKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.kitchenCabinet.baseOneDoor.BaseOneDoorKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.kitchenCabinet.baseTwoDoors.BaseTwoDoorsKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.kitchenCabinet.baseTwoDoors.BaseTwoDoorsKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.kitchenCabinet.preparer.KitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.kitchenCabinet.validator.KitchenCabinetValidator;

@AllArgsConstructor
@Getter
public enum KitchenCabinetTypeEnum {
  BASE_ONE_DOOR(new BaseOneDoorKitchenCabinetPreparer(), new BaseOneDoorKitchenCabinetValidator()),
  BASE_TWO_DOOR(new BaseTwoDoorsKitchenCabinetPreparer(), new BaseTwoDoorsKitchenCabinetValidator())
  ;

  private final KitchenCabinetPreparer preparer;
  private final KitchenCabinetValidator validator;
}
