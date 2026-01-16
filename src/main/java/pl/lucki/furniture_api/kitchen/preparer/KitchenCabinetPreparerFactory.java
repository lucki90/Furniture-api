package pl.lucki.furniture_api.kitchen.preparer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.KitchenCabinetTypeEnum;

@NoArgsConstructor(access = AccessLevel.NONE)
public class KitchenCabinetPreparerFactory {

  public static KitchenCabinetPreparer createStrategy(KitchenCabinetTypeEnum kitchenCabinetType) {
    return kitchenCabinetType
        .getPreparer();
  }
}
