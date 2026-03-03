package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureType;

/**
 * Konfiguracja obudowy dla jednej strony (lewej lub prawej) szafki.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnclosureConfig {

    /**
     * Typ obudowy: NONE, SIDE_PLATE_WITH_PLINTH, SIDE_PLATE_TO_FLOOR, PARALLEL_FILLER_STRIP.
     */
    private EnclosureType type;

    /**
     * Czy generować podporę blendy (tylko dla PARALLEL_FILLER_STRIP).
     * Ignorowane dla innych typów.
     */
    private boolean supportPlate;

    /**
     * Nadpisanie szerokości blendy równoległej w mm (tylko dla PARALLEL_FILLER_STRIP).
     * Jeśli null — używa globalnego ustawienia fillerWidthMm z UserSettings.
     */
    @Min(value = 20, message = "Filler width override must be at least 20mm if set")
    @Max(value = 200, message = "Filler width override must be at most 200mm")
    private Integer fillerWidthOverrideMm;
}
