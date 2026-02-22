package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

@NoArgsConstructor(access = AccessLevel.NONE)
public class KitchenValidatorFactory {

    public static KitchenCabinetValidator createStrategy(KitchenCabinetTypeEnum kitchenCabinetType) {
        return kitchenCabinetType
                .getValidator();
    }
}
