package pl.lucki.furniture_api.infrastructure.exception.mapper;

import jakarta.validation.ConstraintViolation;
import java.util.HashMap;
import java.util.Map;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.validation.FieldError;
import pl.lucki.furniture_api.infrastructure.exception.ErrorMessageCatalog;
import pl.lucki.furniture_api.infrastructure.exception.FieldErrorDetail;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BeanValidationErrorMapper {

    private static final String ARG_NAME_VALUE = "value";

    public static FieldErrorDetail mapFieldError(FieldError fieldError) {
        String code = ValidationMessageCodeMapper.extractCodeFromMessage(fieldError.getDefaultMessage());
        Map<String, String> arguments = extractArgumentsFromFieldError(fieldError);
        return FieldErrorDetail.builder()
                .field(fieldError.getField())
                .code(code)
                .message(ErrorMessageCatalog.resolve(code))
                .arguments(arguments.isEmpty() ? null : arguments)
                .build();
    }

    public static FieldErrorDetail mapConstraintViolation(ConstraintViolation<?> violation) {
        String propertyPath = normalizePropertyPath(violation.getPropertyPath().toString());
        String code = ValidationMessageCodeMapper.extractCodeFromMessage(violation.getMessage());
        Map<String, String> arguments = extractArgumentsFromViolation(violation);
        return FieldErrorDetail.builder()
                .field(propertyPath)
                .code(code)
                .message(ErrorMessageCatalog.resolve(code))
                .arguments(arguments.isEmpty() ? null : arguments)
                .build();
    }

    private static String normalizePropertyPath(String propertyPath) {
        int dotIndex = propertyPath.indexOf('.');
        if (dotIndex >= 0) {
            return propertyPath.substring(dotIndex + 1);
        }
        return propertyPath;
    }

    private static Map<String, String> extractArgumentsFromFieldError(FieldError fieldError) {
        Map<String, String> arguments = new HashMap<>();
        Object[] args = fieldError.getArguments();
        if (args == null || args.length <= 1) {
            return arguments;
        }
        String argName = determineArgumentName(fieldError.getDefaultMessage(), fieldError.getCodes());
        for (int i = 1; i < args.length; i++) {
            Object arg = args[i];
            if (arg instanceof Number) {
                arguments.putIfAbsent(argName, String.valueOf(arg));
            }
        }
        return arguments;
    }

    private static String determineArgumentName(String code, String[] codes) {
        String fromMessage = determineArgumentNameFromMessage(code);
        if (fromMessage != null) {
            return fromMessage;
        }
        if (codes != null) {
            for (String candidate : codes) {
                if (candidate.contains("Min")) {
                    return "min";
                }
                if (candidate.contains("Max")) {
                    return "max";
                }
            }
        }
        return ARG_NAME_VALUE;
    }

    private static String determineArgumentNameFromMessage(String message) {
        if (message == null) {
            return null;
        }
        if (message.endsWith(".min") || message.contains(".min.")
                || message.contains("greater") || message.contains("least") || message.contains("minimum")) {
            return "min";
        }
        if (message.endsWith(".max") || message.contains(".max.")
                || message.contains("less") || message.contains("most") || message.contains("maximum")) {
            return "max";
        }
        return null;
    }

    private static Map<String, String> extractArgumentsFromViolation(ConstraintViolation<?> violation) {
        Map<String, String> arguments = new HashMap<>();
        Map<String, Object> attrs = violation.getConstraintDescriptor().getAttributes();
        if (attrs.get("min") != null) {
            arguments.putIfAbsent("min", String.valueOf(attrs.get("min")));
        }
        if (attrs.get("max") != null) {
            arguments.putIfAbsent("max", String.valueOf(attrs.get("max")));
        }
        if (attrs.containsKey(ARG_NAME_VALUE) && !arguments.containsKey("min") && !arguments.containsKey("max")) {
            Object value = attrs.get(ARG_NAME_VALUE);
            String annotationType = violation.getConstraintDescriptor().getAnnotation().annotationType()
                    .getSimpleName();
            String argName = determineArgumentNameFromViolation(violation.getMessage(), annotationType);
            if (value != null) {
                arguments.put(argName, String.valueOf(value));
            }
        }
        return arguments;
    }

    private static String determineArgumentNameFromViolation(String message, String annotationType) {
        if ("Min".equals(annotationType) || "DecimalMin".equals(annotationType)) {
            return "min";
        }
        if ("Max".equals(annotationType) || "DecimalMax".equals(annotationType)) {
            return "max";
        }
        String fromMessage = determineArgumentNameFromMessage(message);
        return fromMessage != null ? fromMessage : ARG_NAME_VALUE;
    }
}
