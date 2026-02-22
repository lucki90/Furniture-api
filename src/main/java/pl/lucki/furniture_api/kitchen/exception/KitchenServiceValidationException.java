package pl.lucki.furniture_api.kitchen.exception;

import java.util.List;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

public class KitchenServiceValidationException extends BaseValidationException {

    public KitchenServiceValidationException(String message) {
        super(message);
    }

    public KitchenServiceValidationException(List<String> errors) {
        super(String.join("; ", errors));
    }

    public KitchenServiceValidationException(String message, Exception e) {
        super(message, e);
    }
}
