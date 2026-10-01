package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Ostrzeżenie układu projektu (np. narożnika), które nie blokuje kalkulacji ani zapisu.
 *
 * <p>{@code code} jest stabilnym kluczem tłumaczenia (np. {@code warning.corner.front.blocked}), a
 * {@code arguments} wypełniają placeholdery {@code {{klucz}}} w komunikacie.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LayoutWarningResponse {

    private String code;

    private Map<String, String> arguments;
}
