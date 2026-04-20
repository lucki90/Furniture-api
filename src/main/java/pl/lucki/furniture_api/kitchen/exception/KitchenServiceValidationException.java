package pl.lucki.furniture_api.kitchen.exception;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

@Getter
@SuppressWarnings("java:S110") // S110: exception hierarchy intentionally deep
public class KitchenServiceValidationException extends BaseValidationException {

    private final transient List<String> errors;

    public KitchenServiceValidationException(String code, String logMessage) {
        super(code, logMessage);
        this.errors = List.of();
    }

    public KitchenServiceValidationException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage, arguments);
        this.errors = List.of();
    }

    /**
     * Constructor for multiple validation errors. Keeps the generic validation code for the envelope and stores
     * detailed error codes so the REST layer can expose them in the response body.
     */
    public KitchenServiceValidationException(List<String> errors) {
        super(
                "ex.validation.failed",
                "Kitchen validation failed: " + String.join("; ", errors),
                Map.of("errors", String.join("; ", errors))
        );
        this.errors = List.copyOf(errors);
    }

    public KitchenServiceValidationException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
        this.errors = List.of();
    }
}
