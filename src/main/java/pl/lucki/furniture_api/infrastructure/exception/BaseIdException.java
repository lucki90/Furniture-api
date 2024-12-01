package pl.lucki.furniture_api.infrastructure.exception;

import lombok.Getter;

@Getter
public abstract class BaseIdException extends RuntimeException {

    private final String errorId;

    protected BaseIdException(String message) {
        super(message);
        this.errorId = ExceptionIdGenerator.newId();
    }


    protected BaseIdException(String message, Throwable cause) {
        super(message, cause);
        this.errorId = ExceptionIdGenerator.newId();
    }


    protected BaseIdException(String message, String errorId) {
        super(message);
        this.errorId = errorId;
    }

    @Override
    public String getMessage() {
        return super.getMessage() + "|errorId=" + errorId;
    }

}
