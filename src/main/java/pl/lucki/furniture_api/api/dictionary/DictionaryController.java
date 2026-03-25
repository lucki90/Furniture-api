package pl.lucki.furniture_api.api.dictionary;

import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import pl.lucki.furniture_api.api.dictionary.dto.AllDictionariesResponse;
import pl.lucki.furniture_api.api.dictionary.dto.DictionaryItemResponse;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;

/**
 * Controller dla słowników (dropdown options). Endpointy zwracają listy opcji do rozwijanych list w UI.
 */
@RestController
@RequestMapping("/dictionaries")
@Validated
@RequiredArgsConstructor
public class DictionaryController {

    private final CabinetDictionaryService cabinetDictionaryService;

    /**
     * Pobiera wszystkie opcje słownikowe dla formularza szafek.
     * GET /api/furniture/dictionaries/all-options?lang=pl
     *
     * @param lang Kod języka: "pl" (domyślny) lub "en"
     */
    @GetMapping("/all-options")
    public ResponseEntity<AllDictionariesResponse> getAllOptions(
            @RequestParam(defaultValue = "pl") String lang) {
        return ResponseEntity.ok(cabinetDictionaryService.buildAll(lang));
    }

    /**
     * Pobiera dostępne typy otwarcia szafek.
     * GET /api/furniture/dictionaries/opening-types
     *
     * @deprecated Użyj GET /dictionaries/all-options — zwraca openingTypes w polu openingTypes
     */
    @GetMapping("/opening-types")
    public ResponseEntity<List<DictionaryItemResponse>> getOpeningTypes() {
        List<DictionaryItemResponse> openingTypes = Arrays.stream(OpeningModelEnum.values())
                .map(this::mapOpeningType)
                .toList();
        return ResponseEntity.ok(openingTypes);
    }

    private DictionaryItemResponse mapOpeningType(OpeningModelEnum type) {
        return switch (type) {
            case HANDLE -> new DictionaryItemResponse(type.name(), "Uchwyt",         "Otwieranie za pomocą uchwytu");
            case CLICK  -> new DictionaryItemResponse(type.name(), "Click (TIP-ON)", "Otwieranie przez naciśnięcie frontu");
            case MILLED -> new DictionaryItemResponse(type.name(), "Frezowany",      "Otwieranie za pomocą wyfrezowanego uchwytu");
            case NONE   -> new DictionaryItemResponse(type.name(), "Brak",           "Bez systemu otwierania");
        };
    }
}
