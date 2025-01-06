package pl.lucki.furniture_api.domain.board.front.strategy.drawer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.NONE)
public class DrawerCalcFactory {

    public static DrawerCalcInterface createStrategy(DrawerModelEnum drawerModelEnum) {
        return drawerModelEnum.getDrawerCalc();
    }
}
