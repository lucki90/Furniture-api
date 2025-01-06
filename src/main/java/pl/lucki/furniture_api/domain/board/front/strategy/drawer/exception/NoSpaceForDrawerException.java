package pl.lucki.furniture_api.domain.board.front.strategy.drawer.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseCalculationException;

public class NoSpaceForDrawerException extends BaseCalculationException {

    public NoSpaceForDrawerException(String message) {
        super(message);
    }
}
