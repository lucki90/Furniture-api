package pl.lucki.furniture_api.domain.board.drawer.exception;

import java.util.Map;
import pl.lucki.furniture_api.infrastructure.exception.BaseCalculationException;

@SuppressWarnings("java:S110") // S110: exception hierarchy intentionally deep
public class DrawerCalculationException extends BaseCalculationException {

    public DrawerCalculationException(String code, String logMessage) {
        super(code, logMessage);
    }

    public DrawerCalculationException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage, arguments);
    }

    /**
     * Use when the failure is caused by user-provided input (returns HTTP 422).
     */
    public DrawerCalculationException(String code, String logMessage, Map<String, String> arguments,
            boolean userInputError) {
        super(code, logMessage, arguments, userInputError);
    }
}
