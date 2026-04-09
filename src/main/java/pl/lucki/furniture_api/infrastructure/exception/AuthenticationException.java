package pl.lucki.furniture_api.infrastructure.exception;

/**
 * Wyjątek dla błędów autentykacji (zły email/hasło, duplikat, token, itp.).
 */
public class AuthenticationException extends BaseIdException {

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Exception e) {
        super(message, e);
    }
}

