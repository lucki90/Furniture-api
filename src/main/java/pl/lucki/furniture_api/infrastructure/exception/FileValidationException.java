package pl.lucki.furniture_api.infrastructure.exception;

import java.util.Map;

/**
 * Wyjątek dla błędów walidacji plików (rozmiar, typ MIME, itp.).
 */
public class FileValidationException extends BaseValidationException {

    public FileValidationException(String code, String logMessage) {
        super(code, logMessage);
    }

    public FileValidationException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage, arguments);
    }

    public FileValidationException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
    }
}
