package pl.lucki.furniture_api.infrastructure.exception;

import java.util.Map;
import lombok.Getter;

@Getter
public class BaseCalculationException extends BaseIdException {

    private final transient Map<String, String> arguments;

    public BaseCalculationException(String code, String logMessage) {
        super(code, logMessage);
        this.arguments = Map.of();
    }

    public BaseCalculationException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage);
        this.arguments = Map.copyOf(arguments != null ? arguments : Map.of());
    }

    public BaseCalculationException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
        this.arguments = Map.of();
    }

    public BaseCalculationException(String code, String logMessage, Map<String, String> arguments, Throwable cause) {
        super(code, logMessage, cause);
        this.arguments = Map.copyOf(arguments != null ? arguments : Map.of());
    }

}
