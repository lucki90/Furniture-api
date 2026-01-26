package pl.lucki.furniture_api.infrastructure.service.translation;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.translation.model.TranslationEntity;
import pl.lucki.furniture_api.infrastructure.service.translation.repository.TranslationRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class TranslationService {

  private final TranslationRepository translationRepository;
  private final Map<String, Map<String, String>> cache = new ConcurrentHashMap<>();

  @PostConstruct
  public void init() {
    loadCache();
  }

  public void loadCache() {
    cache.clear();
    List<TranslationEntity> all = translationRepository.findAll();
    all.forEach(entity -> cache
        .computeIfAbsent(entity.getCategory(), k -> new ConcurrentHashMap<>())
        .put(entity.getKey(), entity.getValue()));
    log.info("Translation cache loaded|categories={}|totalEntries={}", cache.size(), all.size());
  }

  public Map<String, String> getByCategory(String category) {
    Map<String, String> categoryTranslations = cache.get(category);
    if (categoryTranslations == null) {
      return Map.of();
    }
    return categoryTranslations.entrySet().stream()
        .collect(Collectors.toMap(
            e -> category + "." + e.getKey(),
            Map.Entry::getValue
        ));
  }

  public Map<String, String> getByCategories(List<String> categories) {
    return categories.stream()
        .flatMap(category -> getByCategory(category).entrySet().stream())
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> b));
  }

  public String translate(String category, String key) {
    Map<String, String> categoryTranslations = cache.get(category);
    if (categoryTranslations == null) {
      log.warn("Translation category not found|category={}", category);
      return key;
    }
    String value = categoryTranslations.get(key);
    if (value == null) {
      log.warn("Translation key not found|category={}|key={}", category, key);
      return key;
    }
    return value;
  }

  public Map<String, String> getAll() {
    return cache.entrySet().stream()
        .flatMap(categoryEntry -> categoryEntry.getValue().entrySet().stream()
            .map(keyEntry -> Map.entry(
                categoryEntry.getKey() + "." + keyEntry.getKey(),
                keyEntry.getValue()
            )))
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }
}
