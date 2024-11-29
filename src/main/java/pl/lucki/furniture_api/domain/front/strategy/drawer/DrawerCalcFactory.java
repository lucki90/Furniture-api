package pl.lucki.furniture_api.domain.front.strategy.drawer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.front.strategy.drawer.antaro.AntaroBlumDrawerCalc;

@NoArgsConstructor(access = AccessLevel.NONE)
public class DrawerCalcFactory {

    public static DrawerCalcInterface createStrategy() {
        return new AntaroBlumDrawerCalc();//todo doceolowo przekazywac enum z szufladami
    }
}
