package pl.lucki.furniture_api.api.translation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.translation.dto.UpsertTranslationRequest;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

/**
 * Endpoint dla tłumaczeń. Parametr lang (opcjonalny, default "PL") przyjmuje wartości "pl"/"en" (case-insensitive) —
 * normalizacja do uppercase po stronie serwisu.
 */
@RestController
@RequestMapping("/translation")
@RequiredArgsConstructor
@Validated
@Slf4j
@LogExecutionTime(thresholdMs = 50)
public class TranslationController {

    private final TranslationService translationService;

    /**
     * Pobiera tłumaczenia dla jednej kategorii. GET /translation?category=MATERIAL&lang=en
     */
    @GetMapping
    public Map<String, String> getByCategory(
            @RequestParam String category,
            @RequestParam(defaultValue = "PL") String lang) {
        log.info("Get translations by category requested|category={}|lang={}", category, lang);
        return translationService.getByCategory(category, lang.toUpperCase());
    }

    /**
     * Pobiera tłumaczenia dla wielu kategorii naraz. GET /translation/batch?categories=MATERIAL,BOARD_NAME&lang=en
     * Limit: maksymalnie 50 kategorii (ochrona przed DDoS)
     */
    @GetMapping("/batch")
    public Map<String, String> getByCategories(
            @RequestParam @Size(max = 50) List<String> categories,
            @RequestParam(defaultValue = "PL") String lang) {
        log.info("Get translations by categories requested|count={}|lang={}", categories.size(), lang);
        return translationService.getByCategories(categories, lang.toUpperCase());
    }

    /**
     * Pobiera wszystkie tłumaczenia. GET /translation/all?lang=en
     */
    @GetMapping("/all")
    public Map<String, String> getAll(
            @RequestParam(defaultValue = "PL") String lang) {
        log.info("Get all translations requested|lang={}", lang);
        return translationService.getAllByLang(lang.toUpperCase());
    }

    /**
     * Upserts one or more translation entries (create or update) for a given key. POST /translation/upsert Body: { key:
     * "BOARD_VARIANT.WHITE", entries: [{lang: "PL", value: "Biały"}, {lang: "EN", value: "White"}] }
     */
    @PostMapping("/upsert")
    public void upsertTranslations(@Valid @RequestBody UpsertTranslationRequest request) {
        log.info("Upsert translations requested|key={}|entries={}", request.getKey(), request.getEntries().size());
        for (UpsertTranslationRequest.LangValue entry : request.getEntries()) {
            translationService.upsert(request.getKey(), entry.getLang().toUpperCase(), entry.getValue());
        }
    }

    /**
     * Przeładowuje cache tłumaczeń z bazy danych. POST /translation/reload
     */
    @PostMapping("/reload")
    public void reloadCache() {
        log.info("Reload translation cache requested");
        translationService.loadCache();
    }
}
