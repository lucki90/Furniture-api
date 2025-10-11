package pl.lucki.furniture_api.domain.jobs.exception;

import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

public class JobServiceException extends BaseValidationException {

    public JobServiceException(String message) {
        super(message);
    }

    public JobServiceException(String message, Exception e) {
        super(message, e);
    }
}
