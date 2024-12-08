package pl.lucki.furniture_api.infrastructure.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
@Slf4j
public class GeneralRestExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String VALIDATION_EXCEPTION = "Validation exception";

    @ExceptionHandler({
            Exception.class
    })
    public ResponseEntity<Object> badRequestException(RuntimeException ex, WebRequest request) {
        StringBuilder stringBuilder = new StringBuilder();
        log.error(stringBuilder.append("|message=").append(ex.getMessage()).toString(), ex);
        return handleExceptionInternal(ex, ex.getMessage(), new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler({
            BaseNotFoundException.class
    })
    public ResponseEntity<Object> handleNotFoundException(BaseIdException ex, WebRequest request) {
        return handleException(ex, request, HttpStatus.NO_CONTENT);
    }

    @ExceptionHandler({
            BaseCalculationException.class
    })
    public ResponseEntity<Object> handleCalculationException(BaseIdException ex, WebRequest request) {
        return handleException(ex, request, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler({
            BaseValidationException.class
    })
    public ResponseEntity<Object> handleValidationException(BaseIdException ex, WebRequest request) {
        StringBuilder stringBuilder = new StringBuilder();
        log.error(stringBuilder.append("|errorId=").append(ex.getErrorId())
                        .append("|message=").append(ex.getMessage())
                        .append("|httpStatus=").append(HttpStatus.NOT_ACCEPTABLE.name())
                        .toString(),
                ex);

        ExceptionResponse response = ExceptionResponse.builder()
                .error(VALIDATION_EXCEPTION)
                .errorId(ex.getErrorId())
                .message(ex.getMessage())
                .build();

        return handleExceptionInternal(ex, response, new HttpHeaders(), HttpStatus.NOT_ACCEPTABLE, request);

    }


    private ResponseEntity<Object> handleException(BaseIdException ex, WebRequest request, HttpStatus status) {
        StringBuilder stringBuilder = new StringBuilder();
        log.error(stringBuilder.append("|errorId=").append(ex.getErrorId())
                        .append("|message=").append(ex.getMessage())
                        .append("|httpStatus=").append(status.name())
                        .toString(),
                ex);

        return handleExceptionInternal(ex, ex.getErrorId(), new HttpHeaders(), status, request);
    }


}
