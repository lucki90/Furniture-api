package pl.lucki.furniture_api.domain.validation;

import java.util.Map;
import lombok.Getter;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;
import pl.lucki.furniture_api.infrastructure.exception.ErrorCode;
import pl.lucki.furniture_api.infrastructure.exception.ErrorMessageCatalog;
import pl.lucki.furniture_api.infrastructure.exception.FieldErrorDetail;

/**
 * Wyjątek rzucany gdy walidacja wymiarów nie powiedzie się. Zawiera kod błędu i opcjonalne argumenty dla i18n.
 */
@Getter
public class DimensionValidationException extends BaseValidationException {

    private final ErrorCode errorCode;
    private final transient Map<String, String> arguments;

    public DimensionValidationException(ErrorCode errorCode) {
        this(errorCode, "Dimension validation failed", Map.of());
    }

    public DimensionValidationException(ErrorCode errorCode, String logMessage) {
        this(errorCode, logMessage, Map.of());
    }

    public DimensionValidationException(ErrorCode errorCode, Map<String, String> arguments) {
        this(errorCode, "Dimension validation failed", arguments);
    }

    public DimensionValidationException(ErrorCode errorCode, String logMessage, Map<String, String> arguments) {
        super(errorCode.getCode(), logMessage);
        this.errorCode = errorCode;
        this.arguments = Map.copyOf(arguments != null ? arguments : Map.of());
    }

    /**
     * Zwraca FieldErrorDetail dla tego wyjątku.
     */
    public FieldErrorDetail toFieldError() {
        return FieldErrorDetail.builder()
                .code(errorCode.getCode())
                .message(ErrorMessageCatalog.resolve(errorCode.getCode()))
                .arguments(arguments.isEmpty() ? null : arguments)
                .build();
    }

    /**
     * Zwraca FieldErrorDetail z określonym polem.
     */
    public FieldErrorDetail toFieldError(String field) {
        return FieldErrorDetail.builder()
                .field(field)
                .code(errorCode.getCode())
                .message(ErrorMessageCatalog.resolve(errorCode.getCode()))
                .arguments(arguments.isEmpty() ? null : arguments)
                .build();
    }
}
