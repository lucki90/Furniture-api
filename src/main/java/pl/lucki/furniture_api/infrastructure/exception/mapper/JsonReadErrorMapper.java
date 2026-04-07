package pl.lucki.furniture_api.infrastructure.exception.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JsonReadErrorMapper {

    public static String extractJsonErrorCode(HttpMessageNotReadableException ex) {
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
    public static String extractMissingFieldName(HttpMessageNotReadableException ex) {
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
