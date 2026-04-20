package pl.lucki.furniture_api.domain.component.hinge;

import java.util.Map;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

@SuppressWarnings("java:S110") // S110: exception hierarchy intentionally deep
public class HingeValidationException extends BaseValidationException {

    public HingeValidationException(String logMessage) {
        super("ex.validation.failed", logMessage);
    }

    public HingeValidationException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage, arguments);
    }
}
