package pl.lucki.furniture_api.infrastructure.exception;

public class BaseValidationException extends BaseIdException {

    public BaseValidationException(String message) {
        super(message);
    }

    public BaseValidationException(String message, Exception e) {
        super(message, e);
    }

}
