package pl.lucki.furniture_api.infrastructure.exception;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

/**
 * Service for translating error messages based on current locale.
 * Supports fallback to English when translation is not available.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ErrorMessageService {

    private static final String DEFAULT_LANG = "PL";
    private static final String FALLBACK_LANG = "EN";

    private final TranslationService translationService;

    // Cache for quick lookup: lang -> (key -> message)
    private final Map<String, Map<String, String>> errorCache = new ConcurrentHashMap<>();

    /**
     * Translates an error code to a localized message.
     * Uses the current locale from LocaleContextHolder.
     */
    public String translate(ErrorCode errorCode) {
        String lang = getCurrentLanguage();
        return translate(errorCode, lang);
    }

    /**
     * Translates an error code to a message in specified language.
     */
    public String translate(ErrorCode errorCode, String lang) {
        String message = getTranslation(errorCode.getKey(), lang);
        if (message == null || message.equals(errorCode.getKey())) {
            // Fallback to default message
            return errorCode.getDefault();
        }
        return message;
    }

    /**
     * Translates an error code with dynamic parameters.
     * Parameters are inserted using {0}, {1}, etc. placeholders.
     */
    public String translate(ErrorCode errorCode, Object... params) {
        String message = translate(errorCode);
        return formatMessage(message, params);
    }

    /**
     * Translates an error code with named parameters.
     * Parameters are inserted using {name} placeholders.
     */
    public String translateWithParams(ErrorCode errorCode, Map<String, Object> params) {
        String message = translate(errorCode);
        return formatMessageWithNamedParams(message, params);
    }

    /**
     * Gets translation by key.
     */
    public String getTranslation(String key, String lang) {
        try {
            return translationService.translate(key, lang);
        } catch (Exception e) {
            log.warn("Failed to translate error key|key={}|lang={}", key, lang);
            return key;
        }
    }

    /**
     * Gets the current language from LocaleContextHolder.
     */
    public String getCurrentLanguage() {
        Locale locale = LocaleContextHolder.getLocale();
        String language = locale.getLanguage().toUpperCase();

        // Map locale to supported languages
        if ("PL".equals(language)) {
            return "PL";
        }
        return "EN"; // Default to English for other languages
    }

    /**
     * Formats message with positional parameters.
     */
    private String formatMessage(String message, Object... params) {
        if (params == null || params.length == 0) {
            return message;
        }

        String result = message;
        for (int i = 0; i < params.length; i++) {
            String placeholder = "{" + i + "}";
            String value = params[i] != null ? params[i].toString() : "";
            result = result.replace(placeholder, value);
        }
        return result;
    }

    /**
     * Formats message with named parameters.
     */
    private String formatMessageWithNamedParams(String message, Map<String, Object> params) {
        if (params == null || params.isEmpty()) {
            return message;
        }

        String result = message;
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            result = result.replace(placeholder, value);
        }
        return result;
    }
}
