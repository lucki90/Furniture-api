package pl.lucki.furniture_api.domain.component.gasLift;

import java.util.Map;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

public class GasLiftValidationException extends BaseValidationException {

    public GasLiftValidationException(String logMessage) {
        super("ex.validation.failed", logMessage);
    }

    public GasLiftValidationException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage, arguments);
    }
}
