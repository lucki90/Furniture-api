package pl.lucki.furniture_api.infrastructure.exception;

/**
 * Wyjątek dla błędów walidacji plików (rozmiar, typ MIME, itp.).
 */
public class FileValidationException extends BaseValidationException {

    public FileValidationException(String message) {
        super(message);
    }

    public FileValidationException(String message, Exception e) {
        super(message, e);
    }
}

