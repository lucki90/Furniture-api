package pl.lucki.furniture_api.domain.validation;

import java.util.Map;
import lombok.Getter;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;
import pl.lucki.furniture_api.infrastructure.exception.ErrorCode;
import pl.lucki.furniture_api.infrastructure.exception.FieldErrorDetail;

/**
 * Wyjątek rzucany gdy walidacja wymiarów nie powiedzie się. Zawiera kod błędu i opcjonalne argumenty dla i18n.
 */
@Getter
public class DimensionValidationException extends BaseValidationException {

    private final ErrorCode errorCode;
    private final transient Map<String, Object> arguments;

    public DimensionValidationException(ErrorCode errorCode) {
        this(errorCode, errorCode.getCode(), Map.of());
    }

    public DimensionValidationException(ErrorCode errorCode, String message) {
        this(errorCode, message, Map.of());
    }

    public DimensionValidationException(ErrorCode errorCode, Map<String, Object> arguments) {
        this(errorCode, errorCode.getCode(), arguments);
    }

    public DimensionValidationException(ErrorCode errorCode, String message, Map<String, Object> arguments) {
        super(message);
        this.errorCode = errorCode;
        this.arguments = Map.copyOf(arguments != null ? arguments : Map.of());
    }

    /**
     * Zwraca FieldErrorDetail dla tego wyjątku.
     */
    public FieldErrorDetail toFieldError() {
        return errorCode.toErrorWithArgs(arguments);
    }

    /**
     * Zwraca FieldErrorDetail z określonym polem.
     */
    public FieldErrorDetail toFieldError(String field) {
        return errorCode.toError(field, arguments);
    }
}
