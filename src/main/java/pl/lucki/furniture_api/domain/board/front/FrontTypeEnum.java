package pl.lucki.furniture_api.domain.board.front;

import pl.lucki.furniture_api.domain.board.front.strategy.NoFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.OneInternalFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.TwoFrontCalcStrategy;
import pl.lucki.furniture_api.domain.board.front.strategy.UpwardsFrontStrategy;
import pl.lucki.furniture_api.domain.board.drawer.DrawerFrontAndBoardsStrategyChooser;

public enum FrontTypeEnum {
  OPEN(NoFrontCalcStrategy.class),
  ONE_DOOR(OneInternalFrontCalcStrategy.class),
  TWO_DOORS(TwoFrontCalcStrategy.class),
  UPWARDS(UpwardsFrontStrategy.class),
  DRAWER(DrawerFrontAndBoardsStrategyChooser.class);

  private final Class<? extends FrontCalcInterface> frontCalc;

  FrontTypeEnum(Class<? extends FrontCalcInterface> frontCalc) {
    this.frontCalc = frontCalc;
  }

  public FrontCalcInterface createCalculator() {
    try {
      return frontCalc.getDeclaredConstructor().newInstance();
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Cannot create front calculator for " + name(), e);
    }
  }
}
