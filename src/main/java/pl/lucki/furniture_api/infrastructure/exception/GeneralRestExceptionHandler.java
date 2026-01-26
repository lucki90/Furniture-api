package pl.lucki.furniture_api.infrastructure.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationException;

@ControllerAdvice
@Slf4j
public class GeneralRestExceptionHandler extends ResponseEntityExceptionHandler {

  private static final String VALIDATION_ERROR = "Validation error";
  private static final String NOT_FOUND_ERROR = "Not found";
  private static final String CALCULATION_ERROR = "Calculation error";
  private static final String TRANSLATION_ERROR = "Translation error";
  private static final String INTERNAL_ERROR = "Internal server error";

  @ExceptionHandler(BaseNotFoundException.class)
  public ResponseEntity<Object> handleNotFoundException(BaseNotFoundException ex, WebRequest request) {
    return buildErrorResponse(ex, HttpStatus.NOT_FOUND, NOT_FOUND_ERROR, request);
  }

  @ExceptionHandler(TranslationException.class)
  public ResponseEntity<Object> handleTranslationException(TranslationException ex, WebRequest request) {
    return buildErrorResponse(ex, HttpStatus.NOT_FOUND, TRANSLATION_ERROR, request);
  }

  @ExceptionHandler(BaseCalculationException.class)
  public ResponseEntity<Object> handleCalculationException(BaseCalculationException ex, WebRequest request) {
    return buildErrorResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR, CALCULATION_ERROR, request);
  }

  @ExceptionHandler(BaseValidationException.class)
  public ResponseEntity<Object> handleValidationException(BaseValidationException ex, WebRequest request) {
    return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, VALIDATION_ERROR, request);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> handleAllExceptions(Exception ex, WebRequest request) {
    String errorId = ExceptionIdGenerator.newId();
    log.error("errorId={}|message={}|httpStatus={}", errorId, ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, ex);

    ExceptionResponse response = ExceptionResponse.builder()
        .error(INTERNAL_ERROR)
        .errorId(errorId)
        .message(ex.getMessage())
        .build();

    return handleExceptionInternal(ex, response, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
  }

  private ResponseEntity<Object> buildErrorResponse(BaseIdException ex, HttpStatus status, String errorType,
      WebRequest request) {
    log.error("errorId={}|message={}|httpStatus={}", ex.getErrorId(), ex.getOriginalMessage(), status, ex);

    ExceptionResponse response = ExceptionResponse.builder()
        .error(errorType)
        .errorId(ex.getErrorId())
        .message(ex.getOriginalMessage())
        .build();

    return handleExceptionInternal(ex, response, new HttpHeaders(), status, request);
  }
}
