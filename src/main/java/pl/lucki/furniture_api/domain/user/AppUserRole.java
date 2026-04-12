package pl.lucki.furniture_api.domain.user;

import java.util.Locale;
import lombok.Getter;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

@Getter
public enum AppUserRole {
    USER,
    SYSTEM;

    public static AppUserRole fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new BaseValidationException(
                    "ex.user.role.invalid",
                    "User role cannot be null or blank"
            );
        }
        try {
            return AppUserRole.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BaseValidationException(
                    "ex.user.role.invalid",
                    "Unknown user role: " + value,
                    e
            );
        }
    }
}
