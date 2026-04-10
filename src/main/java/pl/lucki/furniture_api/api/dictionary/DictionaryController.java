package pl.lucki.furniture_api.api.dictionary;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.dictionary.dto.AllDictionariesResponse;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;

/**
 * Controller dla słowników (dropdown options). Endpoint'y zwracają listy opcji do rozwijanych list w UI.
 */
@RestController
@RequestMapping("/dictionaries")
@Validated
@RequiredArgsConstructor
@Slf4j
@LogExecutionTime(thresholdMs = 50)
public class DictionaryController {

    private final CabinetDictionaryService cabinetDictionaryService;

    /**
     * Pobiera wszystkie opcje słownikowe dla formularza szafek. GET /api/furniture/dictionaries/all-options?lang=pl
     *
     * @param lang Kod języka: "pl" (domyślny) lub "en"
     */
    @GetMapping("/all-options")
    public ResponseEntity<AllDictionariesResponse> getAllOptions(
            @RequestParam(defaultValue = "pl") String lang) {
        log.info("Dictionary options requested|lang={}", lang);
        AllDictionariesResponse response = cabinetDictionaryService.buildAll(lang);
        return ResponseEntity.ok(response);
    }
}
