package pl.lucki.furniture_api.infrastructure.exception;

import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

/**
 * Serwis do tłumaczenia komunikatów błędów.
 *
 * UWAGA: W nowym podejściu API zwraca kody błędów, a frontend je tłumaczy.
 * Ten serwis jest używany głównie do:
 * - Logowania błędów w czytelnej formie
 * - Wewnętrznych komunikatów (np. w wyjątkach domenowych)
 * - Tłumaczeń dla innych celów niż API responses
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ErrorMessageService {

    private static final String DEFAULT_LANG = "PL";

    private final TranslationService translationService;

    /**
     * Tłumaczy kod błędu na komunikat w aktualnym języku.
     * Używane głównie do logowania.
     */
    public String translate(ErrorCode errorCode) {
        return translate(errorCode.getCode(), getCurrentLanguage());
    }

    /**
     * Tłumaczy kod błędu na komunikat w określonym języku.
     */
    public String translate(ErrorCode errorCode, String lang) {
        return translate(errorCode.getCode(), lang);
    }

    /**
     * Tłumaczy kod (String) na komunikat.
     */
    public String translate(String code, String lang) {
        try {
            String translation = translationService.translate(code, lang);
            if (translation != null && !translation.equals(code)) {
                return translation;
            }
        } catch (Exception e) {
            log.warn("Failed to translate error code|code={}|lang={}", code, lang);
        }
        // Fallback - zwróć sam kod
        return code;
    }

    /**
     * Tłumaczy kod błędu z parametrami pozycyjnymi.
     * Parametry są wstawiane jako {0}, {1}, etc.
     */
    public String translate(ErrorCode errorCode, Object... params) {
        String message = translate(errorCode);
        return formatMessage(message, params);
    }

    /**
     * Tłumaczy kod błędu z nazwanymi parametrami.
     * Parametry są wstawiane jako {{name}}.
     */
    public String translateWithParams(ErrorCode errorCode, Map<String, Object> params) {
        String message = translate(errorCode);
        return formatMessageWithNamedParams(message, params);
    }

    /**
     * Zwraca aktualny język z LocaleContextHolder.
     */
    public String getCurrentLanguage() {
        Locale locale = LocaleContextHolder.getLocale();
        String language = locale.getLanguage().toUpperCase();

        if ("PL".equals(language)) {
            return "PL";
        }
        return "EN"; // Domyślnie angielski
    }

    /**
     * Formatuje komunikat z parametrami pozycyjnymi {0}, {1}, etc.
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
     * Formatuje komunikat z nazwanymi parametrami {{name}}.
     */
    private String formatMessageWithNamedParams(String message, Map<String, Object> params) {
        if (params == null || params.isEmpty()) {
            return message;
        }

        String result = message;
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            // Obsługuj oba formaty: {name} i {{name}}
            String placeholder1 = "{" + entry.getKey() + "}";
            String placeholder2 = "{{" + entry.getKey() + "}}";
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            result = result.replace(placeholder1, value);
            result = result.replace(placeholder2, value);
        }
        return result;
    }
}
