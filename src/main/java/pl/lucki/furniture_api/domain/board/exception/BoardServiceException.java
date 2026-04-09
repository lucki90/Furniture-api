package pl.lucki.furniture_api.domain.board.exception;

import java.util.Map;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

public class BoardServiceException extends BaseValidationException {

    public BoardServiceException(String code, String logMessage) {
        super(code, logMessage);
    }

    public BoardServiceException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage, arguments);
    }

    public BoardServiceException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
    }
}
