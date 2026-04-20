package pl.lucki.furniture_api.domain.component.gasLift; 

import java.util.Map;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

@SuppressWarnings("java:S110") // S110: exception hierarchy intentionally deep
public class GasLiftValidationException extends BaseValidationException {

    public GasLiftValidationException(String logMessage) {
        super("ex.validation.failed", logMessage);
    }

    public GasLiftValidationException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage, arguments);
    }
}
