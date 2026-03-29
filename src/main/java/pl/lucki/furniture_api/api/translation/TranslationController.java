package pl.lucki.furniture_api.api.translation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

/**
 * Endpoint dla tłumaczeń. Parametr lang (opcjonalny, default "PL") przyjmuje wartości
 * "pl"/"en" (case-insensitive) — normalizacja do uppercase po stronie serwisu.
 */
@RestController
@RequestMapping("/translation")
@RequiredArgsConstructor
@Validated
public class TranslationController {

    private final TranslationService translationService;

    /**
     * Pobiera tłumaczenia dla jednej kategorii.
     * GET /translation?category=MATERIAL&lang=en
     */
    @GetMapping
    public Map<String, String> getByCategory(
            @RequestParam String category,
            @RequestParam(defaultValue = "PL") String lang) {
        return translationService.getByCategory(category, lang.toUpperCase());
    }

    /**
     * Pobiera tłumaczenia dla wielu kategorii naraz.
     * GET /translation/batch?categories=MATERIAL,BOARD_NAME&lang=en
     */
    @GetMapping("/batch")
    public Map<String, String> getByCategories(
            @RequestParam List<String> categories,
            @RequestParam(defaultValue = "PL") String lang) {
        return translationService.getByCategories(categories, lang.toUpperCase());
    }

    /**
     * Pobiera wszystkie tłumaczenia.
     * GET /translation/all?lang=en
     */
    @GetMapping("/all")
    public Map<String, String> getAll(
            @RequestParam(defaultValue = "PL") String lang) {
        return translationService.getAllByLang(lang.toUpperCase());
    }

    /**
     * Upserts one or more translation entries (create or update) for a given key.
     * POST /translation/upsert
     * Body: { key: "BOARD_VARIANT.WHITE", entries: [{lang: "PL", value: "Biały"}, {lang: "EN", value: "White"}] }
     */
    @PostMapping("/upsert")
    public void upsertTranslations(@Valid @RequestBody UpsertTranslationRequest request) {
        for (UpsertTranslationRequest.LangValue entry : request.getEntries()) {
            translationService.upsert(request.getKey(), entry.getLang().toUpperCase(), entry.getValue());
        }
    }

    /**
     * Przeładowuje cache tłumaczeń z bazy danych.
     * POST /translation/reload
     */
    @PostMapping("/reload")
    public void reloadCache() {
        translationService.loadCache();
    }

    @Data
    public static class UpsertTranslationRequest {
        @NotBlank @Size(max = 255) private String key;
        private List<LangValue> entries;

        @Data
        public static class LangValue {
            @NotBlank @Size(max = 10) private String lang;
            @NotBlank @Size(max = 1000) private String value;
        }
    }
}
