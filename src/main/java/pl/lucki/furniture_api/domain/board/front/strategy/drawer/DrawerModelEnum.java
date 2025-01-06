package pl.lucki.furniture_api.domain.board.front.strategy.drawer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.antaro.AntaroBlumDrawerCalc;

@AllArgsConstructor
@Getter
public enum DrawerModelEnum {
    ANTARO(new AntaroBlumDrawerCalc());

    private final DrawerCalcInterface drawerCalc;
}
