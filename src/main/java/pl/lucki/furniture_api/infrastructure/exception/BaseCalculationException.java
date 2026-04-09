package pl.lucki.furniture_api.infrastructure.exception;

public class BaseCalculationException extends BaseIdException {

    public BaseCalculationException(String code, String logMessage) {
        super(code, logMessage);
    }

    public BaseCalculationException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
    }

}
