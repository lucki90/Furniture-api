package pl.lucki.furniture_api.infrastructure.exception.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.infrastructure.exception.ErrorCodeNormalizer;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ValidationMessageCodeMapper {

    private static final String VALIDATION_ERROR_FALLBACK = "ex.validation.error";
    private static final String NOT_FOUND_CODE_FALLBACK = "ex.resource.not.found";

    public static String extractCodeFromMessage(String message) {
        if (message == null) {
            return VALIDATION_ERROR_FALLBACK;
        }

        if (looksLikeErrorCode(message)) {
            return ErrorCodeNormalizer.normalize(message);
        }

        if (message.contains("must be greater than or equal to")) {
            return "ex.field.min";
        }
        if (message.contains("must be less than or equal to")) {
            return "ex.field.max";
        }
        if (message.contains("must not be null")) {
            return "ex.field.required";
        }
        if (message.contains("must not be blank") || message.contains("must not be empty")) {
            return "ex.field.not.blank";
        }
        if (message.contains("size must be")) {
            return "ex.field.size";
        }
        if (message.contains("must be a valid email")) {
            return "ex.field.email.invalid";
        }

        return VALIDATION_ERROR_FALLBACK;
    }

    public static String resolveNotFoundCode(String message) {
        if (looksLikeErrorCode(message)) {
            return ErrorCodeNormalizer.normalize(message);
        }
        return NOT_FOUND_CODE_FALLBACK;
    }

    public static boolean isErrorCode(String value) {
        return looksLikeErrorCode(value);
    }

    private static boolean looksLikeErrorCode(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }

        boolean previousDot = false;
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current == '.') {
                if (i == 0 || i == value.length() - 1 || previousDot) {
                    return false;
                }
                previousDot = true;
                continue;
            }

            if (!Character.isDigit(current) && (current < 'a' || current > 'z')) {
                return false;
            }
            previousDot = false;
        }

        return true;
    }
}

