package pl.lucki.furniture_api.domain.component.hinge;

import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

public class HingeValidationException extends BaseValidationException {

    public HingeValidationException(String logMessage) {
        super("ex.validation.failed", logMessage);
    }
}
