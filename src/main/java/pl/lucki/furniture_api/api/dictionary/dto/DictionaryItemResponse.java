package pl.lucki.furniture_api.api.dictionary.dto;

/**
 * Uniwersalna odpowiedź dla elementu słownika. Używana przez wszystkie endpointy słownikowe (opening-types,
 * drawer-types, etc.)
 */
public record DictionaryItemResponse(
        String code,
        String label,
        String description
) {

    public DictionaryItemResponse(String code, String label) {
        this(code, label, null);
    }
}
