package pl.lucki.furniture_api.domain.board.front.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseCalculationException;

public class FrontCalculationException extends BaseCalculationException {

    public FrontCalculationException(String message) {
        super(message);
    }
}
