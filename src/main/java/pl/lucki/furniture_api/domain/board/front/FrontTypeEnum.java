package pl.lucki.furniture_api.domain.board.front;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.lucki.furniture_api.domain.board.front.strategy.NoFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.OneInternalFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.TwoFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.UpwardsFrontStrategy;
import pl.lucki.furniture_api.domain.board.drawer.DrawerFrontCalcStrategy;

@AllArgsConstructor
@Getter
public enum FrontTypeEnum {
  OPEN(new NoFrontCalcStrategy()),
  ONE_DOOR(new OneInternalFrontCalcStrategy()),
  TWO_DOORS(new TwoFrontCalcStrategy()),
  UPWARDS(new UpwardsFrontStrategy()),
  DRAWER(new DrawerFrontCalcStrategy());

  private final FrontCalcInterface frontCalc;

}
