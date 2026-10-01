package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.List;
import pl.lucki.furniture_api.kitchen.api.dto.response.LayoutWarningResponse;

/**
 * Wynik walidacji narożników projektu bez błędów blokujących.
 *
 * @param topology narożniki projektu wyznaczone z typów ścian
 * @param warnings ostrzeżenia narożników w kolejności wykrycia
 */
public record CrossWallValidationResult(WallTopology topology, List<LayoutWarningResponse> warnings) {

    public CrossWallValidationResult {
        warnings = List.copyOf(warnings);
    }
}
