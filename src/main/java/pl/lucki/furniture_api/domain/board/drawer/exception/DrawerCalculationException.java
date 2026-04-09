package pl.lucki.furniture_api.domain.board.drawer.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseCalculationException;

public class DrawerCalculationException extends BaseCalculationException {

    public DrawerCalculationException(String code, String logMessage) {
        super(code, logMessage);
    }
}
