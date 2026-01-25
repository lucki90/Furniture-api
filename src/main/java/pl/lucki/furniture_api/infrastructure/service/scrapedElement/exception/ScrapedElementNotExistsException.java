package pl.lucki.furniture_api.infrastructure.service.scrapedElement.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;

public class ScrapedElementNotExistsException extends BaseNotFoundException {

  public ScrapedElementNotExistsException(String message) {
    super(message);
  }
}
