package pl.lucki.furniture_api.infrastructure.exception;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ErrorCodeNormalizer {

    public static final String PREFIX = "ex.";

    public static String normalize(String code) {
        if (code == null || code.isBlank()) {
            return code;
        }
        return code.startsWith(PREFIX) ? code : PREFIX + code;
    }
}

