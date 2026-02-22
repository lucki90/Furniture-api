package pl.lucki.furniture_api.infrastructure.service.translation;

import pl.lucki.furniture_api.infrastructure.exception.BaseIdException;

public class TranslationException extends BaseIdException {

    public TranslationException(String message, Exception e) {
        super(message, e);
    }

}
