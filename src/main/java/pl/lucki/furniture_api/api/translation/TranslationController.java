package pl.lucki.furniture_api.api.translation;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

@RestController
@RequestMapping("/translation")
@RequiredArgsConstructor
@Validated
public class TranslationController {

    private final TranslationService translationService;

    @GetMapping
    public Map<String, String> getByCategory(@RequestParam String category) {
        return translationService.getByCategory(category);
    }

    @GetMapping("/batch")
    public Map<String, String> getByCategories(@RequestParam List<String> categories) {
        return translationService.getByCategories(categories);
    }

    @GetMapping("/all")
    public Map<String, String> getAll() {
        return translationService.getAll();
    }

    @PostMapping("/reload")
    public void reloadCache() {
        translationService.loadCache();
    }
}
