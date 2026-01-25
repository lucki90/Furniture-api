package pl.lucki.furniture_api.infrastructure.service.translation;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/translation")
@RequiredArgsConstructor
public class TranslationController {

  private final TranslationService translationService;

  @GetMapping
  public Map<String, String> getTranslation(@RequestParam String lang, @RequestParam String prefix) {
    return translationService.getTranslation(lang, prefix);
  }

  @GetMapping("/batch")
  public Map<String, String> getTranslations(@RequestParam String lang, @RequestParam List<String> prefixes) {
    return translationService.getTranslation(lang, prefixes);
  }
}
