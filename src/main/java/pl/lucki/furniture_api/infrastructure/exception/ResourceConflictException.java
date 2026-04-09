package pl.lucki.furniture_api.infrastructure.exception;

/**
 * Wyjątek dla konfliktów zasobów (np. duplikat emaila, unikalny klucz).
 * Mapowany na HTTP 409 Conflict.
 */
public class ResourceConflictException extends BaseIdException {

    public ResourceConflictException(String code, String logMessage) {
        super(code, logMessage);
    }
}

