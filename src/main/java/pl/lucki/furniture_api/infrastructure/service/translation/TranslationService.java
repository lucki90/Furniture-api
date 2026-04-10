package pl.lucki.furniture_api.infrastructure.service.translation;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.persistence.entity.translation.TranslationEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.translation.TranslationRepository;

/**
 * Service for translation lookups. Uses cache with translation_key + lang structure. Translation keys follow the
 * format: CATEGORY.KEY (e.g., MATERIAL.CHIPBOARD)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TranslationService {

    private static final String DEFAULT_LANG = "PL";

    private final TranslationRepository translationRepository;

    // Cache structure: lang -> translationKey -> value
    private final Map<String, Map<String, String>> cache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        loadCache();
    }

    public void loadCache() {
        cache.clear();
        List<TranslationEntity> all = translationRepository.findAll();
        all.forEach(entity -> cache
                .computeIfAbsent(entity.getLang(), k -> new ConcurrentHashMap<>())
                .put(entity.getTranslationKey(), entity.getValue()));
        log.info("Translation cache loaded|languages={}|totalEntries={}", cache.size(), all.size());
    }

    /**
     * Gets all translations for a language.
     */
    public Map<String, String> getAllByLang(String lang) {
        Map<String, String> langTranslations = cache.get(lang);
        if (langTranslations == null) {
            return Map.of();
        }
        return Map.copyOf(langTranslations);
    }

    /**
     * Gets all translations for the default language (PL).
     */
    public Map<String, String> getAll() {
        return getAllByLang(DEFAULT_LANG);
    }

    /**
     * Gets translations by category prefix (e.g., "MATERIAL" returns all MATERIAL.* keys).
     */
    public Map<String, String> getByCategory(String category) {
        return getByCategory(category, DEFAULT_LANG);
    }

    /**
     * Gets translations by category prefix for a specific language.
     */
    public Map<String, String> getByCategory(String category, String lang) {
        Map<String, String> langTranslations = cache.get(lang);
        if (langTranslations == null) {
            return Map.of();
        }
        String prefix = category + ".";
        return langTranslations.entrySet().stream()
                .filter(e -> e.getKey().startsWith(prefix))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    /**
     * Gets translations by multiple category prefixes.
     */
    public Map<String, String> getByCategories(List<String> categories) {
        return getByCategories(categories, DEFAULT_LANG);
    }

    /**
     * Gets translations by multiple category prefixes for a specific language.
     */
    public Map<String, String> getByCategories(List<String> categories, String lang) {
        return categories.stream()
                .flatMap(category -> getByCategory(category, lang).entrySet().stream())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> b));
    }

    /**
     * Translates a key using the default language.
     */
    public String translate(String translationKey) {
        return translate(translationKey, DEFAULT_LANG);
    }

    /**
     * Translates a key for a specific language.
     */
    public String translate(String translationKey, String lang) {
        Map<String, String> langTranslations = cache.get(lang);
        if (langTranslations == null) {
            log.warn("Translation language not found|lang={}", lang);
            return translationKey;
        }
        String value = langTranslations.get(translationKey);
        if (value == null) {
            log.warn("Translation key not found|key={}|lang={}", translationKey, lang);
            return translationKey;
        }
        return value;
    }

    /**
     * Upserts a translation entry: if the key+lang combination exists, updates the value; otherwise creates a new
     * entry. Also updates the cache immediately.
     *
     * @param translationKey the translation key (e.g., "COLOR.RAL9016_BIALY")
     * @param lang           the language code (e.g., "PL", "EN")
     * @param value          the translated value
     */
    public void upsert(String translationKey, String lang, String value) {
        TranslationEntity entity = translationRepository
                .findByTranslationKeyAndLang(translationKey, lang)
                .orElseGet(() -> TranslationEntity.builder()
                        .translationKey(translationKey)
                        .lang(lang)
                        .build());

        entity.setValue(value);
        translationRepository.save(entity);

        // Update cache immediately
        cache.computeIfAbsent(lang, k -> new ConcurrentHashMap<>())
                .put(translationKey, value);

        log.debug("Upserted translation|key={}|lang={}|value={}", translationKey, lang, value);
    }

    /**
     * Clears all translations in the cache. Called before full reload.
     */
    public void clearCache() {
        cache.clear();
    }

}
