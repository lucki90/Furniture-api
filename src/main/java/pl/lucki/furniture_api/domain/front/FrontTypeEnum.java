package pl.lucki.furniture_api.domain.front;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.lucki.furniture_api.domain.front.strategy.NoFrontCalcStrategy;
import pl.lucki.furniture_api.domain.front.strategy.door.OneInternalFrontCalcStrategy;
import pl.lucki.furniture_api.domain.front.strategy.door.TwoFrontCalcStrategy;
import pl.lucki.furniture_api.domain.front.strategy.door.UpwardsFrontStrategy;
import pl.lucki.furniture_api.domain.front.strategy.drawer.DrawerFrontCalcStrategy;

@AllArgsConstructor
@Getter
public enum FrontTypeEnum {
    OPEN("Otwarta", new NoFrontCalcStrategy()),
    ONE_DOOR("Jedne drzwi", new OneInternalFrontCalcStrategy()),
    TWO_DOORS("Dwoje drzwi", new TwoFrontCalcStrategy()),
    UPWARDS("Otwierane do góry/dołu", new UpwardsFrontStrategy()),
    DRAWER("Szuflady", new DrawerFrontCalcStrategy());

    private final String name;
    private final FrontCalcInterface frontCalc;

}
