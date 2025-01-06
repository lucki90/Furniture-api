package pl.lucki.furniture_api.infrastructure.service.translation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TranslationService {

    private static final String EXCEPTION_MESSAGE = "Error loading translation files";
    private static final String FAIL_TO_LOAD_TRANSLATION_MSG = "Failed to load translation file. Will try load default translation file.|lang=";
    private final MessageSource messageSource;

    @Value("${translation.default.path}")
    private String defaultTranslationPath;

    public Map<String, String> getTranslation(String lang, String prefix) {
        Locale locale = Locale.forLanguageTag(lang);
        Map<String, String> translations;

        // Load all properties
        Properties props = getProperties(lang);

        // Filter properties with the given prefix
        translations = props.stringPropertyNames().stream()
                .filter(key -> key.startsWith(prefix))
                .collect(Collectors.toMap(key -> key, key -> messageSource.getMessage(key, null, locale), (a, b) -> b));

        return translations;
    }

    public String getSpecificTranslation(String lang, String variableName) {
        Properties props = getProperties(lang);
        return props.getProperty(variableName);
    }

    private Properties getProperties(String lang) {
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
        return props;
    }

    public Map<String, String> getTranslation(String lang, List<String> prefixes) {
        Locale locale = Locale.forLanguageTag(lang);
        Map<String, String> translations;

        // Load all properties
        Properties props = getProperties(lang);

        // Filter properties with the given prefix
        translations = props.stringPropertyNames().stream()
                .filter(key -> prefixes.stream().anyMatch(key::startsWith))
                .collect(Collectors.toMap(key -> key, key -> messageSource.getMessage(key, null, locale), (a, b) -> b));

        return translations;
    }
}