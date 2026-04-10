package pl.lucki.furniture_api.infrastructure.exception;

import java.util.Map;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Centrala fallbackowych komunikatow EN mapowanych po code. Frontend nadal powinien preferowac tlumaczenie po code, a
 * message traktowac jako fallback.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ErrorMessageCatalog {

    private static final String DEFAULT_VALIDATION_MESSAGE = "Validation failed.";
    private static final String DEFAULT_NOT_FOUND_MESSAGE = "Resource not found.";
    private static final String DEFAULT_AUTH_MESSAGE = "Authentication failed.";
    private static final String DEFAULT_CONFLICT_MESSAGE = "Request conflicts with current resource state.";
    private static final String DEFAULT_SERVER_MESSAGE = "Unexpected server error.";

    private static final Map<String, String> MESSAGES = Map.ofEntries(
            Map.entry("ex.validation.failed", DEFAULT_VALIDATION_MESSAGE),
            Map.entry("ex.validation.error", DEFAULT_VALIDATION_MESSAGE),
            Map.entry("ex.field.required", "This field is required."),
            Map.entry("ex.field.not.blank", "This field cannot be blank."),
            Map.entry("ex.field.min", "Value is below minimum allowed."),
            Map.entry("ex.field.max", "Value exceeds maximum allowed."),
            Map.entry("ex.field.size", "Field size is out of allowed range."),
            Map.entry("ex.field.email.invalid", "Email format is invalid."),
            Map.entry("ex.resource.not.found", DEFAULT_NOT_FOUND_MESSAGE),
            Map.entry("ex.translation.not.found", "Translation key was not found."),
            Map.entry("ex.auth.duplicate.email", "Email is already in use."),
            Map.entry("ex.auth.invalid.credentials", "Invalid email or password."),
            Map.entry("ex.auth.account.deactivated", "Account is inactive."),
            Map.entry("ex.auth.invalid.refresh.token", "Invalid token."),
            Map.entry("ex.auth.user.not.found", "User not found."),
            Map.entry("ex.json.malformed", "Malformed JSON request."),
            Map.entry("ex.json.invalid.value", "JSON contains invalid value."),
            Map.entry("ex.json.unexpected.char", "JSON contains an unexpected character."),
            Map.entry("ex.json.incomplete", "JSON is incomplete."),
            Map.entry("ex.json.missing.field", "JSON is missing a required field."),
            Map.entry("ex.json.invalid.format", "JSON has invalid format."),
            Map.entry("ex.calculation.error", "Calculation failed."),
            Map.entry("ex.calculation.failed", "Calculation failed."),
            Map.entry("ex.calculation.drawer.slide.depth.too.small", "Drawer slide depth is too small."),
            Map.entry("ex.calculation.drawer.slide.length.not.found",
                    "No drawer slide length is available for given depth."),
            Map.entry("ex.calculation.drawer.back.height.too.small", "Drawer back height is too small."),
            Map.entry("ex.calculation.drawer.value.not.found", "Required drawer configuration value was not found."),
            Map.entry("ex.file.type.not.allowed", "File content type is invalid."),
            Map.entry("ex.file.size.exceeds.limit", "File size exceeds allowed limit."),
            Map.entry("ex.validation.gas.lift.width.out.of.range", "Gas lift width is out of allowed range."),
            Map.entry("ex.validation.gas.lift.height.out.of.range", "Gas lift height is out of allowed range."),
            Map.entry("ex.validation.gas.lift.not.found", "No gas lift matches the provided dimensions."),
            Map.entry("ex.validation.hinge.not.found", "No hinge configuration matches provided dimensions/weight."),
            Map.entry("ex.workspace.gap.too.small", "Workspace gap is below the minimum allowed value."),
            Map.entry("ex.internal.error", DEFAULT_SERVER_MESSAGE),
            Map.entry("ex.illegal.argument", "Invalid request argument.")
    );

    public static String resolve(String code) {
        if (code == null || code.isBlank()) {
            return DEFAULT_SERVER_MESSAGE;
        }

        String normalizedCode = ErrorCodeNormalizer.normalize(code);
        String predefined = MESSAGES.get(normalizedCode);
        if (predefined != null) {
            return predefined;
        }

        if (normalizedCode.startsWith("ex.auth.")) {
            return DEFAULT_AUTH_MESSAGE;
        }
        if (normalizedCode.startsWith("ex.json.")
                || normalizedCode.startsWith("ex.field.")
                || normalizedCode.startsWith("ex.validation.")) {
            return DEFAULT_VALIDATION_MESSAGE;
        }
        if (normalizedCode.endsWith(".not.found")) {
            return DEFAULT_NOT_FOUND_MESSAGE;
        }
        if (normalizedCode.contains("duplicate") || normalizedCode.contains("taken") || normalizedCode.contains(
                "conflict")) {
            return DEFAULT_CONFLICT_MESSAGE;
        }

        return DEFAULT_SERVER_MESSAGE;
    }
}

