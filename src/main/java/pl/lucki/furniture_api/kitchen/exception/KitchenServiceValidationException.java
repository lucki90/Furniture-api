package pl.lucki.furniture_api.kitchen.exception;

import java.util.List;
import java.util.Map;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

public class KitchenServiceValidationException extends BaseValidationException {

    public KitchenServiceValidationException(String code, String logMessage) {
        super(code, logMessage);
    }

    public KitchenServiceValidationException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage, arguments);
    }

    public KitchenServiceValidationException(List<String> errors) {
        super(String.join("; ", errors), "Kitchen validation failed: " + String.join("; ", errors));
    }

    public KitchenServiceValidationException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
    }
}
