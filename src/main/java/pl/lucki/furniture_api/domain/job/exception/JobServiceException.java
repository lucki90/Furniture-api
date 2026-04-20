package pl.lucki.furniture_api.domain.job.exception;

import java.util.Map;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

@SuppressWarnings("java:S110") // S110: exception hierarchy intentionally deep
public class JobServiceException extends BaseValidationException {

    public JobServiceException(String code, String logMessage) {
        super(code, logMessage);
    }

    public JobServiceException(String code, String logMessage, Map<String, String> arguments) {
        super(code, logMessage, arguments);
    }

    public JobServiceException(String code, String logMessage, Throwable cause) {
        super(code, logMessage, cause);
    }
}
