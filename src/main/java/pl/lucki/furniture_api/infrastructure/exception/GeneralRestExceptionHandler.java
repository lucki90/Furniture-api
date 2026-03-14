package pl.lucki.furniture_api.infrastructure.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationException;

/**
 * Globalny handler wyjątków dla API REST. Obsługuje wszystkie typy wyjątków i zwraca ustandaryzowane odpowiedzi
 * błędów.
 * <p>
 * Odpowiedzi zawierają kody błędów (zamiast przetłumaczonych komunikatów), a frontend sam tłumaczy komunikaty na
 * podstawie aktualnego języka.
 */
@ControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GeneralRestExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    private static final String LOG_ERROR_PATTERN = "errorId={}|message={}|httpStatus={}";
    private static final String ARG_NAME_VALUE = "value";

    private final ErrorMessageService errorMessageService;

    // ============ Obsługa wyjątków domenowych ============

    @ExceptionHandler(BaseNotFoundException.class)
    public ResponseEntity<Object> handleNotFoundException(BaseNotFoundException ex, WebRequest request) {
        return buildErrorResponse(ex, HttpStatus.NOT_FOUND, "NOT_FOUND", "resource.not.found", request);
    }

    @ExceptionHandler(TranslationException.class)
    public ResponseEntity<Object> handleTranslationException(TranslationException ex, WebRequest request) {
        return buildErrorResponse(ex, HttpStatus.NOT_FOUND, "TRANSLATION_ERROR", "translation.not.found", request);
    }

    @ExceptionHandler(BaseCalculationException.class)
    public ResponseEntity<Object> handleCalculationException(BaseCalculationException ex, WebRequest request) {
        return buildErrorResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR, "CALCULATION_ERROR", "calculation.failed",
                request);
    }

    @ExceptionHandler(BaseValidationException.class)
    public ResponseEntity<Object> handleValidationException(BaseValidationException ex, WebRequest request) {
        String message = ex.getOriginalMessage();

        // Jeśli brak wiadomości — fallback do ogólnego kodu
        if (message == null || message.isBlank()) {
            return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, VALIDATION_ERROR, "validation.failed", request);
        }

        // Rozdziel wielokrotne błędy (KitchenServiceValidationException joinuje je z "; ")
        List<FieldErrorDetail> errors = Arrays.stream(message.split("; "))
                .map(String::trim)
                .filter(m -> !m.isEmpty())
                .map(m -> FieldErrorDetail.builder().code(m).build())
                .toList();

        log.warn("errorId={}|validationErrors={}|httpStatus={}", ex.getErrorId(), errors, HttpStatus.BAD_REQUEST);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title(VALIDATION_ERROR)
                .errorId(ex.getErrorId())
                .status(HttpStatus.BAD_REQUEST.value())
                .path(getRequestPath(request))
                .errors(errors)
                .build();

        return handleExceptionInternal(ex, response, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    // ============ Obsługa walidacji @Valid (Bean Validation) ============

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        String errorId = ExceptionIdGenerator.newId();
        List<FieldErrorDetail> errors = new ArrayList<>();

        // Przetwarzanie błędów walidacji
        ex.getBindingResult().getAllErrors().forEach(error -> {
            if (error instanceof FieldError fieldError) {
                FieldErrorDetail detail = mapFieldError(fieldError);
                errors.add(detail);
            } else {
                // Global error (nie związany z konkretnym polem)
                errors.add(FieldErrorDetail.builder()
                        .code(extractCodeFromMessage(error.getDefaultMessage()))
                        .build());
            }
        });

        log.warn("errorId={}|validationErrors={}|httpStatus={}", errorId, errors, HttpStatus.BAD_REQUEST);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title(VALIDATION_ERROR)
                .errorId(errorId)
                .status(HttpStatus.BAD_REQUEST.value())
                .path(getRequestPath(request))
                .errors(errors)
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // ============ Obsługa ConstraintViolationException (walidacja @Validated na parametrach) ============

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
        String errorId = ExceptionIdGenerator.newId();

        List<FieldErrorDetail> errors = ex.getConstraintViolations().stream()
                .map(this::mapConstraintViolation)
                .toList();

        log.warn("errorId={}|validationErrors={}|httpStatus={}", errorId, errors, HttpStatus.BAD_REQUEST);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title(VALIDATION_ERROR)
                .errorId(errorId)
                .status(HttpStatus.BAD_REQUEST.value())
                .path(getRequestPath(request))
                .errors(errors)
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
        String jsonErrorCode = extractJsonErrorCode(ex);
        Map<String, Object> arguments = new HashMap<>();

        // Dla brakującego pola, dodaj nazwę pola do argumentów
        if ("json.missing.field".equals(jsonErrorCode)) {
            String fieldName = extractMissingFieldName(ex);
            if (fieldName != null) {
                arguments.put("field", fieldName);
            }
        }

        log.warn(LOG_ERROR_PATTERN, errorId, ex.getMessage(), HttpStatus.BAD_REQUEST);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title("BAD_REQUEST")
                .errorId(errorId)
                .status(HttpStatus.BAD_REQUEST.value())
                .path(getRequestPath(request))
                .code(jsonErrorCode)
                .arguments(arguments.isEmpty() ? null : arguments)
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // ============ Fallback dla pozostałych wyjątków ============

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleAllExceptions(Exception ex, WebRequest request) {
        String errorId = ExceptionIdGenerator.newId();
        log.error(LOG_ERROR_PATTERN, errorId, ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, ex);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title("INTERNAL_ERROR")
                .errorId(errorId)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .path(getRequestPath(request))
                .code("internal.error")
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

        log.error(LOG_ERROR_PATTERN, ex.getErrorId(), ex.getOriginalMessage(), status, ex);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .title(title)
                .errorId(ex.getErrorId())
                .status(status.value())
                .path(getRequestPath(request))
                .code(code)
                .build();

        return handleExceptionInternal(ex, response, new HttpHeaders(), status, request);
    }

    @Nullable
    private String getRequestPath(@Nullable WebRequest request) {
        if (request instanceof ServletWebRequest servletRequest) {
            return servletRequest.getRequest().getRequestURI();
        }
        return null;
    }

    /**
     * Mapuje FieldError z Bean Validation na FieldErrorDetail. Wyciąga kod błędu z komunikatu lub używa domyślnego.
     */
    private FieldErrorDetail mapFieldError(FieldError fieldError) {
        String field = fieldError.getField();
        String defaultMessage = fieldError.getDefaultMessage();

        // Próbuj wyciągnąć kod i argumenty z adnotacji walidacyjnej
        String code = extractCodeFromMessage(defaultMessage);
        Map<String, Object> arguments = extractArgumentsFromFieldError(fieldError);

        return FieldErrorDetail.builder()
                .field(field)
                .code(code)
                .arguments(arguments.isEmpty() ? null : arguments)
                .build();
    }

    /**
     * Mapuje ConstraintViolation na FieldErrorDetail.
     */
    private FieldErrorDetail mapConstraintViolation(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath().toString();
        // Usuń prefix metody (np. "calculateCabinet.request.height" -> "request.height")
        int dotIndex = propertyPath.indexOf('.');
        if (dotIndex >= 0) {
            propertyPath = propertyPath.substring(dotIndex + 1);
        }

        String code = extractCodeFromMessage(violation.getMessage());
        Map<String, Object> arguments = extractArgumentsFromViolation(violation);

        return FieldErrorDetail.builder()
                .field(propertyPath)
                .code(code)
                .arguments(arguments.isEmpty() ? null : arguments)
                .build();
    }

    /**
     * Wyciąga kod błędu z komunikatu. Jeśli komunikat wygląda jak kod (np. "wall.height.min"), zwraca go. W przeciwnym
     * razie generuje kod z komunikatu.
     */
    private String extractCodeFromMessage(String message) {
        if (message == null) {
            return "validation.error";
        }

        // Jeśli komunikat wygląda jak kod (zawiera tylko małe litery, cyfry, kropki)
        if (message.matches("^[a-z0-9]+(\\.[a-z0-9]+)*$")) {
            return message;
        }

        // Standardowe mapowanie komunikatów Bean Validation na kody
        if (message.contains("must be greater than or equal to")) {
            return "field.min";
        }
        if (message.contains("must be less than or equal to")) {
            return "field.max";
        }
        if (message.contains("must not be null")) {
            return "field.required";
        }
        if (message.contains("must not be blank") || message.contains("must not be empty")) {
            return "field.not.blank";
        }
        if (message.contains("size must be")) {
            return "field.size";
        }
        if (message.contains("must be a valid email")) {
            return "field.email.invalid";
        }

        // Fallback - generuj kod z pierwszych słów komunikatu
        return "validation.error";
    }

    /**
     * Wyciąga argumenty z FieldError (np. min, max z adnotacji @Min, @Max).
     */
    private Map<String, Object> extractArgumentsFromFieldError(FieldError fieldError) {
        Map<String, Object> arguments = new HashMap<>();

        Object[] args = fieldError.getArguments();
        if (args != null && args.length > 1) {
            // args[0] to zwykle nazwa pola, reszta to parametry adnotacji
            for (int i = 1; i < args.length; i++) {
                Object arg = args[i];
                if (arg instanceof Number) {
                    // Określ nazwę argumentu na podstawie kodu błędu lub typu adnotacji
                    String argName = determineArgumentName(fieldError, arg);
                    if (!arguments.containsKey(argName)) {
                        arguments.put(argName, arg);
                    }
                }
            }
        }

        return arguments;
    }

    /**
     * Określa nazwę argumentu (min/max/value) na podstawie kodu błędu i adnotacji.
     */
    private String determineArgumentName(FieldError fieldError, Object arg) {
        String code = fieldError.getDefaultMessage();
        String[] codes = fieldError.getCodes();

        // 1. Sprawdź kod błędu (message) - np. "wall.height.min" zawiera "min"
        if (code != null) {
            if (code.endsWith(".min") || code.contains(".min.")) {
                return "min";
            }
            if (code.endsWith(".max") || code.contains(".max.")) {
                return "max";
            }
            // Sprawdź też standardowe komunikaty Bean Validation
            if (code.contains("greater") || code.contains("least") || code.contains("minimum")) {
                return "min";
            }
            if (code.contains("less") || code.contains("most") || code.contains("maximum")) {
                return "max";
            }
        }

        // 2. Sprawdź kody adnotacji (np. "Min", "Max", "Size")
        if (codes != null) {
            for (String c : codes) {
                if (c.contains("Min")) {
                    return "min";
                }
                if (c.contains("Max")) {
                    return "max";
                }
            }
        }

        // 3. Fallback
        return ARG_NAME_VALUE;
    }

    /**
     * Wyciąga argumenty z ConstraintViolation.
     */
    private Map<String, Object> extractArgumentsFromViolation(ConstraintViolation<?> violation) {
        Map<String, Object> arguments = new HashMap<>();

        // Pobierz atrybuty z adnotacji
        Map<String, Object> attrs = violation.getConstraintDescriptor().getAttributes();
        String message = violation.getMessage();
        String annotationType = violation.getConstraintDescriptor()
                .getAnnotation().annotationType().getSimpleName();

        // Jeśli adnotacja ma bezpośrednio "min" lub "max" (np. @Size)
        arguments.computeIfAbsent("min", k -> attrs.get("min"));
        arguments.computeIfAbsent("max", k -> attrs.get("max"));

        // @Min i @Max używają "value" - musimy je przemapować
        if (attrs.containsKey("value") && !arguments.containsKey("min") && !arguments.containsKey("max")) {
            Object value = attrs.get("value");
            String argName = determineArgumentNameFromViolation(message, annotationType);
            arguments.put(argName, value);
        }

        return arguments;
    }

    /**
     * Określa nazwę argumentu dla ConstraintViolation.
     */
    private String determineArgumentNameFromViolation(String message, String annotationType) {
        // 1. Sprawdź typ adnotacji
        if ("Min".equals(annotationType) || "DecimalMin".equals(annotationType)) {
            return "min";
        }
        if ("Max".equals(annotationType) || "DecimalMax".equals(annotationType)) {
            return "max";
        }

        // 2. Sprawdź kod błędu (message)
        if (message != null) {
            if (message.endsWith(".min") || message.contains(".min.")) {
                return "min";
            }
            if (message.endsWith(".max") || message.contains(".max.")) {
                return "max";
            }
        }

        return ARG_NAME_VALUE;
    }

    private String extractJsonErrorCode(HttpMessageNotReadableException ex) {
        String message = ex.getMessage();
        if (message == null) {
            return "json.malformed";
        }

        if (message.contains("Cannot deserialize value of type")) {
            return "json.invalid.value";
        }
        if (message.contains("Unexpected character")) {
            return "json.unexpected.char";
        }
        if (message.contains("Unexpected end-of-input")) {
            return "json.incomplete";
        }
        if (message.contains("Missing required creator property")) {
            return "json.missing.field";
        }

        return "json.invalid.format";
    }

    @Nullable
    private String extractMissingFieldName(HttpMessageNotReadableException ex) {
        String message = ex.getMessage();
        if (message != null && message.contains("Missing required creator property")) {
            int start = message.indexOf('\'');
            int end = message.indexOf('\'', start + 1);
            if (start >= 0 && end > start) {
                return message.substring(start + 1, end);
            }
        }
        return null;
    }
}
