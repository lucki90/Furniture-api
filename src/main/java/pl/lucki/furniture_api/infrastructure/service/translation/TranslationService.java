package pl.lucki.furniture_api.infrastructure.service.translation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

@Slf4j
@Service
@RequiredArgsConstructor
public class TranslationService {

    private static final String DOT = ".";
    private static final String EXCEPTION_MESSAGE = "Error loading translation files";
    private static final String FAIL_TO_LOAD_TRANSLATION_MSG = "Failed to load translation file. Will try load default translation file.|lang=";
    private final MessageSource messageSource;

    @Value("${translation.default.path}")
    private String defaultTranslationPath;

    public Map<String, String> getTranslation(String lang, String prefix) {
        Locale locale = Locale.forLanguageTag(lang);
        Map<String, String> translations = new HashMap<>();

        // Load all properties
        Properties props = new Properties();
        try {
            props.load(getClass().getResourceAsStream("/translation/messages_" + lang + ".properties"));
        } catch (Exception e) {
            try {
                log.info(FAIL_TO_LOAD_TRANSLATION_MSG + lang);
                props.load(getClass().getResourceAsStream(defaultTranslationPath));
            } catch (Exception ex) {
                log.error(EXCEPTION_MESSAGE, e);
                throw new TranslationException(EXCEPTION_MESSAGE, e);
            }
        }

        // Filter properties with the given prefix
        props.stringPropertyNames().stream()
                .filter(key -> key.startsWith(prefix + DOT))
                .forEach(key -> translations.put(key, messageSource.getMessage(key, null, locale)));

        return translations;
    }
}