package pl.lucki.furniture_api.infrastructure.exception;

import lombok.Getter;

@Getter
public class BaseIdException extends RuntimeException {

    private final String errorId;
    private final String code;
    private final String logMessage;

    public BaseIdException(String code, String logMessage) {
        super(code);
        this.errorId = ExceptionIdGenerator.newId();
        this.code = code;
        this.logMessage = normalizeLogMessage(code, logMessage);
    }

    public BaseIdException(String code, String logMessage, Throwable cause) {
        super(code, cause);
        this.errorId = ExceptionIdGenerator.newId();
        this.code = code;
        this.logMessage = normalizeLogMessage(code, logMessage);
    }


    public String getOriginalMessage() {
        return super.getMessage();
    }

    private static String normalizeLogMessage(String code, String logMessage) {
        if (logMessage == null || logMessage.isBlank()) {
            return code;
        }
        return logMessage;
    }
}
