package pl.lucki.furniture_api.api.dictionary;

import java.util.Arrays;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.dictionary.dto.DictionaryItemResponse;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;

/**
 * Controller dla słowników (dropdown options). Endpointy zwracają listy opcji do rozwijanych list w UI.
 */
@RestController
@RequestMapping("/dictionaries")
@Validated
public class DictionaryController {

    /**
     * Pobiera dostępne typy otwarcia szafek. GET /api/dictionaries/opening-types
     */
    @GetMapping("/opening-types")
    public ResponseEntity<List<DictionaryItemResponse>> getOpeningTypes() {
        List<DictionaryItemResponse> openingTypes = Arrays.stream(OpeningModelEnum.values())
                .map(this::mapOpeningType)
                .toList();

        return ResponseEntity.ok(openingTypes);
    }

    //TODO wywolac zapytanie do bazy
    private DictionaryItemResponse mapOpeningType(OpeningModelEnum type) {
        return switch (type) {
            case HANDLE -> new DictionaryItemResponse(
                    type.name(),
                    "Uchwyt",
                    "Otwieranie za pomocą uchwytu"
            );
            case CLICK -> new DictionaryItemResponse(
                    type.name(),
                    "Click (TIP-ON)",
                    "Otwieranie przez naciśnięcie frontu"
            );
            case MILLED -> new DictionaryItemResponse(
                    type.name(),
                    "Frezowany",
                    "Otwieranie za pomocą wyfrezowanego uchwytu"
            );
            case NONE -> new DictionaryItemResponse(
                    type.name(),
                    "Brak",
                    "Bez systemu otwierania (np. szafka otwarta)"
            );
        };
    }

    // Przyszłe endpointy:
    // GET /dictionaries/drawer-types
    // GET /dictionaries/hinge-types
    // GET /dictionaries/material-types
    // etc.
}
