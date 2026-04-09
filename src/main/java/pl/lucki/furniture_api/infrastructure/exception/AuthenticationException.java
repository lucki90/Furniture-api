package pl.lucki.furniture_api.infrastructure.exception;

/**
 * Wyjątek dla błędów autentykacji (zły email/hasło, duplikat, token, itp.).
 */
public class AuthenticationException extends BaseIdException {

    public AuthenticationException(String code, String logMessage) {
        super(code, logMessage);
    }

    public AuthenticationException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
    }
}

