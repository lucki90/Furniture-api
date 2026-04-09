package pl.lucki.furniture_api.infrastructure.exception;

public class BaseValidationException extends BaseIdException {

    public BaseValidationException(String code, String logMessage) {
        super(code, logMessage);
    }

    public BaseValidationException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
    }

}
