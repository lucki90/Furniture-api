package pl.lucki.furniture_api.infrastructure.exception;

/**
 * Wyjątek dla błędów walidacji plików (rozmiar, typ MIME, itp.).
 */
public class FileValidationException extends BaseValidationException {

    public FileValidationException(String code, String logMessage) {
        super(code, logMessage);
    }

    public FileValidationException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
    }
}

