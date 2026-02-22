package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

@NoArgsConstructor(access = AccessLevel.NONE)
public class KitchenCabinetPreparerFactory {

    public static KitchenCabinetPreparer createStrategy(KitchenCabinetTypeEnum kitchenCabinetType) {
        return kitchenCabinetType
                .getPreparer();
    }
}
