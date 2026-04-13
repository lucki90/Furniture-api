package pl.lucki.furniture_api.infrastructure.exception;

import java.util.Map;
import lombok.Getter;

@Getter
public class BaseCalculationException extends BaseIdException {

    private final transient Map<String, String> arguments;

    /**
     * true  → caused by user-provided input (invalid dimensions, incompatible configuration)
     *         → HTTP 422 Unprocessable Entity
     * false → internal calculation error (missing catalog data, programming error)
     *         → HTTP 500 Internal Server Error
     */
    private final boolean userInputError;

    public BaseCalculationException(String code, String logMessage) {
        super(code, logMessage);
        this.arguments = Map.of();
        this.userInputError = false;
    }

    public BaseCalculationException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage);
        this.arguments = Map.copyOf(arguments != null ? arguments : Map.of());
        this.userInputError = false;
    }

    public BaseCalculationException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
        this.arguments = Map.of();
        this.userInputError = false;
    }

    public BaseCalculationException(String code, String logMessage, Map<String, String> arguments, Throwable cause) {
        super(code, logMessage, cause);
        this.arguments = Map.copyOf(arguments != null ? arguments : Map.of());
        this.userInputError = false;
    }

    /**
     * Constructor for user-input errors (returns HTTP 422).
     * Use when the calculation fails because of invalid user-provided values,
     * not because of internal server/catalog issues.
     */
    public BaseCalculationException(String code, String logMessage, Map<String, String> arguments, boolean userInputError) {
        super(code, logMessage);
        this.arguments = Map.copyOf(arguments != null ? arguments : Map.of());
        this.userInputError = userInputError;
    }
}
