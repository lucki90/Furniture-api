package pl.lucki.furniture_api.domain.board.front.strategy.drawer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.DrawerCalcInterface;

@NoArgsConstructor(access = AccessLevel.NONE)
public class DrawerCalcFactory {

  public static DrawerCalcInterface createStrategy(DrawerModelEnum drawerModelEnum) {
    return drawerModelEnum.getDrawerCalc();
  }
}
