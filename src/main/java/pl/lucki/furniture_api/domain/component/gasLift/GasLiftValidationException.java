package pl.lucki.furniture_api.domain.component.gasLift;

import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

public class GasLiftValidationException extends BaseValidationException {

    public GasLiftValidationException(String logMessage) {
        super("ex.validation.failed", logMessage);
    }
}
