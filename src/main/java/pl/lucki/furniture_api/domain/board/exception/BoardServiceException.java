package pl.lucki.furniture_api.domain.board.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

public class BoardServiceException extends BaseValidationException {

    public BoardServiceException(String message) {
        super(message);
    }

    public BoardServiceException(String message, Exception e) {
        super(message, e);
    }
}
