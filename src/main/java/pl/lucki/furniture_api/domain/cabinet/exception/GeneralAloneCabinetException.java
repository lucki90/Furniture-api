package pl.lucki.furniture_api.domain.cabinet.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

public class GeneralAloneCabinetException extends BaseValidationException {

    public GeneralAloneCabinetException(String message) {
        super(message);
    }
}
