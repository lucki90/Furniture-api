package pl.lucki.furniture_api.domain.board.front.strategy.drawer;

import pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.impl.AntaroBlumDrawerCalc;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.impl.BallSlideSevrollDrawerCalc;

public enum DrawerModelEnum {
  ANTARO(AntaroBlumDrawerCalc.class),
  SEVROLL_BALL(BallSlideSevrollDrawerCalc.class);

  private final Class<? extends DrawerCalcInterface> drawerCalc;

  DrawerModelEnum(Class<? extends DrawerCalcInterface> drawerCalc) {
    this.drawerCalc = drawerCalc;
  }

  public DrawerCalcInterface createCalculator() {
    try {
      return drawerCalc.getDeclaredConstructor().newInstance();
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Cannot create calculator for " + name(), e);
    }
  }


}
