package pl.lucki.furniture_api.infrastructure.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationException;

/**
 * Globalny handler wyjątków dla API REST.
 * Obsługuje wszystkie typy wyjątków i zwraca ustandaryzowane odpowiedzi błędów.
 * Komunikaty są tłumaczone na podstawie ErrorCode i aktualnego języka (Accept-Language).
 */
@ControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GeneralRestExceptionHandler extends ResponseEntityExceptionHandler {

  private final ErrorMessageService errorMessageService;

  // ============ Obsługa wyjątków domenowych ============

  @ExceptionHandler(BaseNotFoundException.class)
  public ResponseEntity<Object> handleNotFoundException(BaseNotFoundException ex, WebRequest request) {
    return buildErrorResponse(ex, HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND_ERROR, request);
  }

  @ExceptionHandler(TranslationException.class)
  public ResponseEntity<Object> handleTranslationException(TranslationException ex, WebRequest request) {
    return buildErrorResponse(ex, HttpStatus.NOT_FOUND, ErrorCode.TRANSLATION_ERROR, request);
  }

  @ExceptionHandler(BaseCalculationException.class)
  public ResponseEntity<Object> handleCalculationException(BaseCalculationException ex, WebRequest request) {
    return buildErrorResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.CALCULATION_ERROR, request);
  }

  @ExceptionHandler(BaseValidationException.class)
  public ResponseEntity<Object> handleValidationException(BaseValidationException ex, WebRequest request) {
    return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, request);
  }

  // ============ Obsługa walidacji @Valid (Bean Validation) ============

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {

    String errorId = ExceptionIdGenerator.newId();
    Map<String, List<String>> fieldErrors = new HashMap<>();
    List<String> globalErrors = new ArrayList<>();

    // Grupowanie błędów per pole
    ex.getBindingResult().getAllErrors().forEach(error -> {
      if (error instanceof FieldError fieldError) {
        fieldErrors.computeIfAbsent(fieldError.getField(), k -> new ArrayList<>())
            .add(fieldError.getDefaultMessage());
      } else {
        globalErrors.add(error.getDefaultMessage());
      }
    });

    log.warn("errorId={}|validationErrors={}|fieldErrors={}|httpStatus={}",
        errorId, globalErrors, fieldErrors, HttpStatus.BAD_REQUEST);

    ExceptionResponse response = ExceptionResponse.builder()
        .error(errorMessageService.translate(ErrorCode.VALIDATION_ERROR))
        .errorId(errorId)
        .message(errorMessageService.translate(ErrorCode.VALIDATION_FAILED))
        .status(HttpStatus.BAD_REQUEST.value())
        .path(getRequestPath(request))
        .validationErrors(globalErrors.isEmpty() ? null : globalErrors)
        .fieldErrors(fieldErrors.isEmpty() ? null : fieldErrors)
        .build();

    return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
  }

  // ============ Obsługa ConstraintViolationException (walidacja @Validated na parametrach) ============

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
    String errorId = ExceptionIdGenerator.newId();

    List<String> violations = ex.getConstraintViolations().stream()
        .map(this::formatConstraintViolation)
        .collect(Collectors.toList());

    log.warn("errorId={}|constraintViolations={}|httpStatus={}",
        errorId, violations, HttpStatus.BAD_REQUEST);

    ExceptionResponse response = ExceptionResponse.builder()
        .error(errorMessageService.translate(ErrorCode.VALIDATION_ERROR))
        .errorId(errorId)
        .message(errorMessageService.translate(ErrorCode.CONSTRAINT_VALIDATION_FAILED))
        .status(HttpStatus.BAD_REQUEST.value())
        .path(getRequestPath(request))
        .validationErrors(violations)
        .build();

    return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
  }

  // ============ Obsługa błędów parsowania JSON ============

  @Override
  protected ResponseEntity<Object> handleHttpMessageNotReadable(
      HttpMessageNotReadableException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {

    String errorId = ExceptionIdGenerator.newId();
    ErrorCode jsonErrorCode = extractJsonErrorCode(ex);
    String userMessage = errorMessageService.translate(jsonErrorCode);

    // For missing field, append the field name
    if (jsonErrorCode == ErrorCode.JSON_MISSING_FIELD) {
      String fieldName = extractMissingFieldName(ex);
      if (fieldName != null) {
        userMessage = userMessage + ": " + fieldName;
      }
    }

    log.warn("errorId={}|message={}|httpStatus={}", errorId, ex.getMessage(), HttpStatus.BAD_REQUEST);

    ExceptionResponse response = ExceptionResponse.builder()
        .error(errorMessageService.translate(ErrorCode.BAD_REQUEST_ERROR))
        .errorId(errorId)
        .message(userMessage)
        .status(HttpStatus.BAD_REQUEST.value())
        .path(getRequestPath(request))
        .build();

    return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
  }

  // ============ Fallback dla pozostałych wyjątków ============

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> handleAllExceptions(Exception ex, WebRequest request) {
    String errorId = ExceptionIdGenerator.newId();
    log.error("errorId={}|message={}|httpStatus={}", errorId, ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, ex);

    ExceptionResponse response = ExceptionResponse.builder()
        .error(errorMessageService.translate(ErrorCode.INTERNAL_ERROR))
        .errorId(errorId)
        .message(errorMessageService.translate(ErrorCode.UNEXPECTED_ERROR))
        .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
        .path(getRequestPath(request))
        .build();

    return handleExceptionInternal(ex, response, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
  }

  // ============ Metody pomocnicze ============

  private ResponseEntity<Object> buildErrorResponse(BaseIdException ex, HttpStatus status, ErrorCode errorCode,
      WebRequest request) {
    log.error("errorId={}|message={}|httpStatus={}", ex.getErrorId(), ex.getOriginalMessage(), status, ex);

    ExceptionResponse response = ExceptionResponse.builder()
        .error(errorMessageService.translate(errorCode))
        .errorId(ex.getErrorId())
        .message(ex.getOriginalMessage())
        .status(status.value())
        .path(getRequestPath(request))
        .build();

    return handleExceptionInternal(ex, response, new HttpHeaders(), status, request);
  }

  private String getRequestPath(WebRequest request) {
    if (request instanceof ServletWebRequest servletRequest) {
      return servletRequest.getRequest().getRequestURI();
    }
    return null;
  }

  private String formatConstraintViolation(ConstraintViolation<?> violation) {
    String propertyPath = violation.getPropertyPath().toString();
    // Usuń prefix metody (np. "calculateCabinet.request.height" -> "request.height")
    if (propertyPath.contains(".")) {
      propertyPath = propertyPath.substring(propertyPath.indexOf('.') + 1);
    }
    return propertyPath + ": " + violation.getMessage();
  }

  private ErrorCode extractJsonErrorCode(HttpMessageNotReadableException ex) {
    String message = ex.getMessage();
    if (message == null) {
      return ErrorCode.JSON_MALFORMED;
    }

    if (message.contains("Cannot deserialize value of type")) {
      return ErrorCode.JSON_INVALID_VALUE;
    }
    if (message.contains("Unexpected character")) {
      return ErrorCode.JSON_UNEXPECTED_CHAR;
    }
    if (message.contains("Unexpected end-of-input")) {
      return ErrorCode.JSON_INCOMPLETE;
    }
    if (message.contains("Missing required creator property")) {
      return ErrorCode.JSON_MISSING_FIELD;
    }

    return ErrorCode.JSON_INVALID_FORMAT;
  }

  private String extractMissingFieldName(HttpMessageNotReadableException ex) {
    String message = ex.getMessage();
    if (message != null && message.contains("Missing required creator property")) {
      int start = message.indexOf("'");
      int end = message.indexOf("'", start + 1);
      if (start > 0 && end > start) {
        return message.substring(start + 1, end);
      }
    }
    return null;
  }
}
