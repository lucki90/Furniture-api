package pl.lucki.furniture_api.infrastructure.service.scrapedElement.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseIdException;

public class ScrapedElementNotExistsException extends BaseIdException {

    public ScrapedElementNotExistsException(String message, Exception e) {
        super(message, e);
    }

    public ScrapedElementNotExistsException(String message) {
        super(message);
    }

}
