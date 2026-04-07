package pl.lucki.furniture_api.infrastructure.exception.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ValidationMessageCodeMapper {

    private static final String VALIDATION_ERROR_FALLBACK = "validation.error";
    private static final String NOT_FOUND_CODE_FALLBACK = "resource.not.found";

    public static String extractCodeFromMessage(String message) {
        if (message == null) {
            return VALIDATION_ERROR_FALLBACK;
        }

        if (looksLikeErrorCode(message)) {
            return message;
        }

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

        return VALIDATION_ERROR_FALLBACK;
    }

    public static String resolveNotFoundCode(String message) {
        if (looksLikeErrorCode(message)) {
            return message;
        }
        return NOT_FOUND_CODE_FALLBACK;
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

