package pl.lucki.furniture_api.infrastructure.exception;

public class BaseNotFoundException extends BaseIdException {

    public BaseNotFoundException(String code, String logMessage) {
        super(code, logMessage);
    }

}
