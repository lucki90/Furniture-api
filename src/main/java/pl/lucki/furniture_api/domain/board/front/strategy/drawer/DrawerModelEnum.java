package pl.lucki.furniture_api.domain.board.front.strategy.drawer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.impl.AntaroBlumDrawerCalc;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.impl.BallSlideSevrollDrawerCalc;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.DrawerCalcInterface;

@AllArgsConstructor
@Getter
public enum DrawerModelEnum {
  ANTARO(new AntaroBlumDrawerCalc()),
  SEVROLL_BALL(new BallSlideSevrollDrawerCalc());

  private final DrawerCalcInterface drawerCalc;
}
