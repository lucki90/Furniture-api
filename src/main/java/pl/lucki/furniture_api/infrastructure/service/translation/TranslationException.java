package pl.lucki.furniture_api.infrastructure.service.translation;

import pl.lucki.furniture_api.infrastructure.exception.BaseIdException;

public class TranslationException extends BaseIdException {

    public TranslationException(String code, String logMessage) {
        super(code, logMessage);
    }

    public TranslationException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
    }

}
