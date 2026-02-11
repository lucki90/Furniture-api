package pl.lucki.furniture_api.domain.validation;

import lombok.Getter;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;
import pl.lucki.furniture_api.infrastructure.exception.ErrorCode;

/**
 * Exception thrown when dimension validation fails.
 * Contains the error code for proper i18n support.
 */
@Getter
public class DimensionValidationException extends BaseValidationException {

    private final ErrorCode errorCode;

    public DimensionValidationException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public DimensionValidationException(ErrorCode errorCode) {
        super(errorCode.getDefault());
        this.errorCode = errorCode;
    }
}
