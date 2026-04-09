package pl.lucki.furniture_api.infrastructure.exception;

import lombok.Getter;

@Getter
public class BaseIdException extends RuntimeException {

    private final String errorId;

    public BaseIdException(String message) {
        super(message);
        this.errorId = ExceptionIdGenerator.newId();
    }

    public BaseIdException(String message, Throwable cause) {
        super(message, cause);
        this.errorId = ExceptionIdGenerator.newId();
    }

    public BaseIdException(String message, String errorId) {
        super(message);
        this.errorId = errorId;
    }

    protected BaseIdException(String message, boolean generateId) {
        super(message);
        this.errorId = generateId ? ExceptionIdGenerator.newId() : null;
    }

    public String getOriginalMessage() {
        return super.getMessage();
    }
}
