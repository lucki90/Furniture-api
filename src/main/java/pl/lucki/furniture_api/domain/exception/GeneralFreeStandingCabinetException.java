package pl.lucki.furniture_api.domain.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

public class GeneralFreeStandingCabinetException extends BaseValidationException {

    public GeneralFreeStandingCabinetException(String message) {
        super(message);
    }
}
