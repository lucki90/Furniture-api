package pl.lucki.furniture_api.infrastructure.exception;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import pl.lucki.furniture_api.domain.validation.DimensionValidationException;
import pl.lucki.furniture_api.infrastructure.exception.mapper.ValidationMessageCodeMapper;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Publiczny kontrakt błędu domenowego: wyjątek walidacji lub kalkulacji jako lista {@link FieldErrorDetail} (kod,
 * komunikat zapasowy, argumenty). Jedno miejsce dla odpowiedzi błędu HTTP i dla wyników zbiorczych, w których błąd
 * dotyczy pojedynczej pozycji (np. przeliczenie listy szafek).
 */
public final class DomainErrorDetails {

    private static final String VALIDATION_FAILED_CODE = "ex.validation.failed";
    private static final String VALIDATION_ERRORS_SEPARATOR = ";\\s*";

    private DomainErrorDetails() {
    }

    public static List<FieldErrorDetail> of(BaseValidationException ex) {
        if (ex instanceof DimensionValidationException dimensionValidationException) {
            return List.of(dimensionValidationException.toFieldError());
        }
        if (ex instanceof KitchenServiceValidationException kitchenValidationException
                && !kitchenValidationException.getErrors().isEmpty()) {
            return kitchenValidationException.getErrors().stream()
                    .map(raw -> toFieldErrorDetail(raw, ex.getArguments()))
                    .toList();
        }

        String message = ex.getCode();

        // Dla nowych wyjątków: pojedynczy code + arguments przekazywane jawnie w wyjątku.
        if (isErrorCode(message)) {
            String normalizedCode = ErrorCodeNormalizer.normalize(message);
            return List.of(FieldErrorDetail.builder()
                    .code(normalizedCode)
                    .message(ErrorMessageCatalog.resolve(normalizedCode))
                    .arguments(ex.getArguments().isEmpty() ? null : new HashMap<>(ex.getArguments()))
                    .build());
        }

        // Jeśli brak wiadomości — fallback do ogólnego kodu
        if (message == null || message.isBlank()) {
            return List.of(validationFailed());
        }

        // Rozdziel wielokrotne błędy (KitchenServiceValidationException joinuje je z "; ")
        List<FieldErrorDetail> errors = Arrays.stream(message.split(VALIDATION_ERRORS_SEPARATOR))
                .map(String::trim)
                .filter(m -> !m.isEmpty())
                .map(raw -> toFieldErrorDetail(raw, ex.getArguments()))
                .toList();
        return errors.isEmpty() ? List.of(validationFailed()) : errors;
    }

    public static List<FieldErrorDetail> of(BaseCalculationException ex) {
        String normalizedCode = ErrorCodeNormalizer.normalize(ex.getCode());
        return List.of(FieldErrorDetail.builder()
                .code(normalizedCode)
                .message(ErrorMessageCatalog.resolve(normalizedCode))
                .arguments(ex.getArguments().isEmpty() ? null : new HashMap<>(ex.getArguments()))
                .build());
    }

    private static FieldErrorDetail validationFailed() {
        return FieldErrorDetail.builder()
                .code(VALIDATION_FAILED_CODE)
                .message(ErrorMessageCatalog.resolve(VALIDATION_FAILED_CODE))
                .build();
    }

    private static FieldErrorDetail toFieldErrorDetail(String raw, Map<String, String> fallbackArguments) {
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

    private static boolean isErrorCode(String value) {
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
}
