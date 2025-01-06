package pl.lucki.furniture_api.infrastructure.service.translation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class TranslationController {

    private final TranslationService translationService;

    public TranslationController(TranslationService translationService) {
        this.translationService = translationService;
    }

    @GetMapping("/translation")
    public Map<String, String> translate(@RequestParam String lang,
                                         @RequestParam String prefix) {
        return translationService.getTranslation(lang, prefix);
    }

    @GetMapping("/translations")
    public Map<String, String> translate(@RequestParam String lang,
                                         @RequestParam List<String> prefixes) {
        return translationService.getTranslation(lang, prefixes);
    }
}