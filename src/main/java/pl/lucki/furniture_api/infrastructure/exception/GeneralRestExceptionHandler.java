package pl.lucki.furniture_api.infrastructure.exception;

import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import pl.lucki.furniture_api.domain.validation.DimensionValidationException;
import pl.lucki.furniture_api.infrastructure.exception.mapper.BeanValidationErrorMapper;
import pl.lucki.furniture_api.infrastructure.exception.mapper.JsonReadErrorMapper;
import pl.lucki.furniture_api.infrastructure.exception.mapper.ValidationMessageCodeMapper;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationException;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Globalny handler wyjątków dla API REST. Obsługuje wszystkie typy wyjątków i zwraca ustandaryzowane odpowiedzi
 * błędów.
 * <p>
 * Odpowiedzi zawierają kody błędów (zamiast przetłumaczonych komunikatów), a frontend sam tłumaczy komunikaty na
 * podstawie aktualnego języka.
 */
@ControllerAdvice
@Slf4j
public class GeneralRestExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    private static final String VALIDATION_FAILED_CODE = "ex.validation.failed";
    private static final String FIELD_ARGUMENT = "field";
    private static final String LOG_ERROR_PATTERN = "errorId={}|errorMessage={}|httpStatus={}";
    private static final String VALIDATION_LOG_PATTERN = "errorId={}|errorMessage={}|validationErrors={}|httpStatus={}";
    private static final String VALIDATION_ERRORS_SEPARATOR = ";\\s*";

    // ============ Obsługa wyjątków domenowych ============

    @ExceptionHandler(BaseNotFoundException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleNotFoundException(BaseNotFoundException ex, WebRequest request) {
        return buildErrorResponse(
                ex,
                HttpStatus.NOT_FOUND,
                "NOT_FOUND",
                ex.getCode(),
                request);
    }

    @ExceptionHandler(TranslationException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleTranslationException(TranslationException ex, WebRequest request) {
        return buildErrorResponse(ex, HttpStatus.NOT_FOUND, "TRANSLATION_ERROR", "ex.translation.not.found", request);
    }

    @ExceptionHandler(BaseCalculationException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleCalculationException(BaseCalculationException ex, WebRequest request) {
        String normalizedCode = ErrorCodeNormalizer.normalize(ex.getCode());
        FieldErrorDetail detail = FieldErrorDetail.builder()
                .code(normalizedCode)
                .message(ErrorMessageCatalog.resolve(normalizedCode))
                .arguments(ex.getArguments().isEmpty() ? null : new HashMap<>(ex.getArguments()))
                .build();
        return buildCalculationErrorResponse(ex, List.of(detail), request);
    }

    @ExceptionHandler(FileValidationException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleFileValidationException(FileValidationException ex, WebRequest request) {
        String code = ex.getCode();
        FieldErrorDetail detail = FieldErrorDetail.builder()
                .code(code)
                .message(ErrorMessageCatalog.resolve(code))
                .arguments(ex.getArguments().isEmpty() ? null : new HashMap<>(ex.getArguments()))
                .build();
        return buildValidationErrorResponse(ex, List.of(detail), request);
    }

    @ExceptionHandler(BaseValidationException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleValidationException(BaseValidationException ex, WebRequest request) {
        if (ex instanceof DimensionValidationException dimensionValidationException) {
            return buildValidationErrorResponse(ex, List.of(dimensionValidationException.toFieldError()), request);
        }
        if (ex instanceof KitchenServiceValidationException kitchenValidationException
                && !kitchenValidationException.getErrors().isEmpty()) {
            List<FieldErrorDetail> errors = kitchenValidationException.getErrors().stream()
                    .map(raw -> toFieldErrorDetail(raw, ex.getArguments()))
                    .toList();
            return buildValidationErrorResponse(ex, errors, request);
        }

        String message = ex.getCode();

        // Dla nowych wyjątków: pojedynczy code + arguments przekazywane jawnie w wyjątku.
        if (isErrorCode(message)) {
            String normalizedCode = ErrorCodeNormalizer.normalize(message);
            FieldErrorDetail detail = FieldErrorDetail.builder()
                    .code(normalizedCode)
                    .message(ErrorMessageCatalog.resolve(normalizedCode))
                    .arguments(ex.getArguments().isEmpty() ? null : new HashMap<>(ex.getArguments()))
                    .build();
            return buildValidationErrorResponse(ex, List.of(detail), request);
        }

        // Jeśli brak wiadomości — fallback do ogólnego kodu
        if (message == null || message.isBlank()) {
            FieldErrorDetail detail = FieldErrorDetail.builder()
                    .code(VALIDATION_FAILED_CODE)
                    .message(ErrorMessageCatalog.resolve(VALIDATION_FAILED_CODE))
                    .build();
            return buildValidationErrorResponse(ex, List.of(detail), request);
        }

        // Rozdziel wielokrotne błędy (KitchenServiceValidationException joinuje je z "; ")
        List<FieldErrorDetail> errors = Arrays.stream(message.split(VALIDATION_ERRORS_SEPARATOR))
                .map(String::trim)
                .filter(m -> !m.isEmpty())
                .map(raw -> toFieldErrorDetail(raw, ex.getArguments()))
                .toList();

        if (errors.isEmpty()) {
            errors = List.of(FieldErrorDetail.builder()
                    .code(VALIDATION_FAILED_CODE)
                    .message(ErrorMessageCatalog.resolve(VALIDATION_FAILED_CODE))
                    .build());
        }

        return buildValidationErrorResponse(ex, errors, request);
    }

    // ============ Obsługa walidacji @Valid (Bean Validation) ============

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            @NonNull MethodArgumentNotValidException ex,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request) {

        String errorId = ExceptionIdGenerator.newId();
        List<FieldErrorDetail> errors = new ArrayList<>();

        // Przetwarzanie błędów walidacji
        ex.getBindingResult().getAllErrors().forEach(error -> {
            if (error instanceof FieldError fieldError) {
                FieldErrorDetail detail = BeanValidationErrorMapper.mapFieldError(fieldError);
                errors.add(detail);
            } else {
                // Global error (niezwiązany z konkretnym polem)
                errors.add(FieldErrorDetail.builder()
                        .code(ValidationMessageCodeMapper.extractCodeFromMessage(error.getDefaultMessage()))
                        .message(ErrorMessageCatalog.resolve(
                                ValidationMessageCodeMapper.extractCodeFromMessage(error.getDefaultMessage())))
                        .build());
            }
        });

        log.warn(VALIDATION_LOG_PATTERN, errorId, ex.getMessage(), errors, HttpStatus.BAD_REQUEST);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title(VALIDATION_ERROR)
                .errorId(errorId)
                .status(HttpStatus.BAD_REQUEST.value())
                .path(getRequestPath(request))
                .code(VALIDATION_FAILED_CODE)
                .message(ErrorMessageCatalog.resolve(VALIDATION_FAILED_CODE))
                .errors(errors)
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // ============ Obsługa ConstraintViolationException (walidacja @Validated na parametrach) ============

    @ExceptionHandler(ConstraintViolationException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
        String errorId = ExceptionIdGenerator.newId();

        List<FieldErrorDetail> errors = ex.getConstraintViolations().stream()
                .map(BeanValidationErrorMapper::mapConstraintViolation)
                .toList();

        log.warn(VALIDATION_LOG_PATTERN, errorId, ex.getMessage(), errors, HttpStatus.BAD_REQUEST);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title(VALIDATION_ERROR)
                .errorId(errorId)
                .status(HttpStatus.BAD_REQUEST.value())
                .path(getRequestPath(request))
                .code(VALIDATION_FAILED_CODE)
                .message(ErrorMessageCatalog.resolve(VALIDATION_FAILED_CODE))
                .errors(errors)
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // ============ Obsługa błędów parsowania JSON ============

    @Override
    protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(
            @NonNull HttpMessageNotReadableException ex,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request) {

        String errorId = ExceptionIdGenerator.newId();
        String jsonErrorCode = JsonReadErrorMapper.extractJsonErrorCode(ex);
        Map<String, String> arguments = new HashMap<>();

        // Dla brakującego pola dodaj nazwę pola do argumentów
        if ("ex.json.missing.field".equals(jsonErrorCode)) {
            String fieldName = JsonReadErrorMapper.extractMissingFieldName(ex);
            if (fieldName != null) {
                arguments.put(FIELD_ARGUMENT, fieldName);
            }
        }

        log.warn(LOG_ERROR_PATTERN, errorId, ex.getMessage(), HttpStatus.BAD_REQUEST);

        FieldErrorDetail detail = FieldErrorDetail.builder()
                .field(arguments.containsKey(FIELD_ARGUMENT) ? String.valueOf(arguments.get(FIELD_ARGUMENT)) : null)
                .code(jsonErrorCode)
                .message(ErrorMessageCatalog.resolve(jsonErrorCode))
                .arguments(arguments.isEmpty() ? null : arguments)
                .build();

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title(VALIDATION_ERROR)
                .errorId(errorId)
                .status(HttpStatus.BAD_REQUEST.value())
                .path(getRequestPath(request))
                .code(VALIDATION_FAILED_CODE)
                .message(ErrorMessageCatalog.resolve(VALIDATION_FAILED_CODE))
                .errors(List.of(detail))
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // ============ Fallback dla pozostałych wyjątków ============

    @ExceptionHandler(ResourceConflictException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleConflictException(ResourceConflictException ex, WebRequest request) {
        return buildErrorResponse(ex, HttpStatus.CONFLICT, "CONFLICT", ex.getCode(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleAuthenticationException(AuthenticationException ex, WebRequest request) {
        return buildErrorResponse(ex, HttpStatus.UNAUTHORIZED, "AUTHENTICATION_ERROR", ex.getCode(), request);
    }

    @ExceptionHandler(ForbiddenException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleForbiddenException(ForbiddenException ex, WebRequest request) {
        return buildErrorResponse(ex, HttpStatus.FORBIDDEN, "FORBIDDEN", ex.getCode(), request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        BaseValidationException exception = new BaseValidationException(
                "ex.illegal.argument",
                ex.getMessage(),
                ex);
        return buildErrorResponse(exception, HttpStatus.BAD_REQUEST, "ILLEGAL_ARGUMENT", "ex.illegal.argument",
                request);
    }

    @ExceptionHandler(Exception.class)
    @SuppressWarnings("unused")
    public ResponseEntity<Object> handleAllExceptions(Exception ex, WebRequest request) {
        String errorId = ExceptionIdGenerator.newId();
        log.error(LOG_ERROR_PATTERN, errorId, ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, ex);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title("INTERNAL_ERROR")
                .errorId(errorId)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .path(getRequestPath(request))
                .code("ex.internal.error")
                .message(ErrorMessageCatalog.resolve("ex.internal.error"))
                .build();

        return handleExceptionInternal(ex, response, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    // ============ Metody pomocnicze ============

    private ResponseEntity<Object> buildErrorResponse(
            BaseIdException ex,
            HttpStatus status,
            String title,
            String code,
            WebRequest request) {

        String normalizedCode = ErrorCodeNormalizer.normalize(code != null ? code : ex.getCode());

        logByStatus(status, ex.getErrorId(), ex.getLogMessage(), ex);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title(title)
                .errorId(ex.getErrorId())
                .status(status.value())
                .path(getRequestPath(request))
                .code(normalizedCode)
                .message(ErrorMessageCatalog.resolve(normalizedCode))
                .arguments(nullableIfEmpty(resolveTopLevelArguments(ex)))
                .build();

        return handleExceptionInternal(ex, response, new HttpHeaders(), status, request);
    }

    private void logByStatus(HttpStatus status, String errorId, String message, Exception ex) {
        if (status.is5xxServerError()) {
            log.error(LOG_ERROR_PATTERN, errorId, message, status, ex);
            return;
        }
        log.warn(LOG_ERROR_PATTERN, errorId, message, status);
    }

    private ResponseEntity<Object> buildValidationErrorResponse(
            BaseValidationException ex,
            List<FieldErrorDetail> errors,
            WebRequest request) {

        log.warn(VALIDATION_LOG_PATTERN, ex.getErrorId(), ex.getMessage(), errors, HttpStatus.BAD_REQUEST);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title(VALIDATION_ERROR)
                .errorId(ex.getErrorId())
                .status(HttpStatus.BAD_REQUEST.value())
                .path(getRequestPath(request))
                .code(VALIDATION_FAILED_CODE)
                .message(ErrorMessageCatalog.resolve(VALIDATION_FAILED_CODE))
                .errors(errors)
                .build();

        return handleExceptionInternal(ex, response, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    private ResponseEntity<Object> buildCalculationErrorResponse(
            BaseCalculationException ex,
            List<FieldErrorDetail> errors,
            WebRequest request) {

        // User-input errors (invalid dimensions, incompatible config) → 422
        // Internal server errors (missing catalog data, programming errors) → 500
        HttpStatus status = ex.isUserInputError()
                ? HttpStatus.UNPROCESSABLE_ENTITY
                : HttpStatus.INTERNAL_SERVER_ERROR;

        if (status.is5xxServerError()) {
            log.error(VALIDATION_LOG_PATTERN, ex.getErrorId(), ex.getMessage(), errors, status, ex);
        } else {
            log.warn(VALIDATION_LOG_PATTERN, ex.getErrorId(), ex.getMessage(), errors, status);
        }

        String normalizedCode = ErrorCodeNormalizer.normalize(ex.getCode());
        String title = ex.isUserInputError() ? VALIDATION_ERROR : "CALCULATION_ERROR";
        ApiErrorResponse response = ApiErrorResponse.builder()
                .title(title)
                .errorId(ex.getErrorId())
                .status(status.value())
                .path(getRequestPath(request))
                .code(normalizedCode)
                .message(ErrorMessageCatalog.resolve(normalizedCode))
                .arguments(nullableIfEmpty(resolveTopLevelArguments(ex)))
                .errors(errors)
                .build();

        return handleExceptionInternal(ex, response, new HttpHeaders(), status, request);
    }

    private FieldErrorDetail toFieldErrorDetail(String raw, Map<String, String> fallbackArguments) {
        String[] parts = raw.split("\\|");
        String messagePart = parts[0].trim();
        String code = isErrorCode(messagePart)
                ? ErrorCodeNormalizer.normalize(messagePart)
                : ValidationMessageCodeMapper.extractCodeFromMessage(messagePart);

        Map<String, String> arguments = new HashMap<>();
        for (int i = 1; i < parts.length; i++) {
            String token = parts[i].trim();
            int eqIdx = token.indexOf('=');
            if (eqIdx <= 0 || eqIdx == token.length() - 1) {
                continue;
            }
            String key = token.substring(0, eqIdx).trim();
            String value = token.substring(eqIdx + 1).trim();
            if (!key.isEmpty() && !value.isEmpty()) {
                arguments.put(key, value);
            }
        }

        if (arguments.isEmpty() && fallbackArguments != null && !fallbackArguments.isEmpty()) {
            arguments.putAll(fallbackArguments);
        }

        return FieldErrorDetail.builder()
                .code(code)
                .message(ErrorMessageCatalog.resolve(code))
                .arguments(arguments.isEmpty() ? null : arguments)
                .build();
    }

    private Map<String, String> resolveTopLevelArguments(BaseIdException ex) {
        if (ex instanceof BaseValidationException validationException) {
            if (validationException.getArguments().isEmpty()) {
                return Map.of();
            }
            return new HashMap<>(validationException.getArguments());
        }
        if (ex instanceof BaseCalculationException calculationException) {
            if (calculationException.getArguments().isEmpty()) {
                return Map.of();
            }
            return new HashMap<>(calculationException.getArguments());
        }
        return Map.of();
    }

    @Nullable
    private Map<String, String> nullableIfEmpty(Map<String, String> arguments) {
        return arguments.isEmpty() ? null : arguments;
    }

    private boolean isErrorCode(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }

        // Format: ex.segment1.segment2... ; segment = [a-z0-9]+ (bez pustych segmentow).
        if (!value.startsWith("ex.")) {
            return false;
        }

        boolean previousWasDot = true;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '.') {
                if (previousWasDot) {
                    return false;
                }
                previousWasDot = true;
                continue;
            }
            if (!Character.isLowerCase(ch) && !Character.isDigit(ch)) {
                return false;
            }
            previousWasDot = false;
        }
        return !previousWasDot;
    }

    @Nullable
    private String getRequestPath(@Nullable WebRequest request) {
        if (request instanceof ServletWebRequest servletRequest) {
            return servletRequest.getRequest().getRequestURI();
        }
        return null;
    }

}
