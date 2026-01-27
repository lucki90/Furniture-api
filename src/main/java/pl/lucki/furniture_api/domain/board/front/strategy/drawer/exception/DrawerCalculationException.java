package pl.lucki.furniture_api.domain.board.front.strategy.drawer.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseCalculationException;

public class DrawerCalculationException extends BaseCalculationException {

  public DrawerCalculationException(String message) {
    super(message);
  }
}
