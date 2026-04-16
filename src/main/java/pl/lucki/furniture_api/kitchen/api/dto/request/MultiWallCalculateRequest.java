package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do kalkulacji projektu kuchni z wieloma ścianami. Nie wymaga nazwy projektu - służy tylko do kalkulacji bez
 * zapisu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MultiWallCalculateRequest {

    @NotEmpty(message = "At least one wall is required")
    @Valid
    private List<ProjectWallRequest> walls;

    /**
     * Opcjonalna lista połączeń między ścianami (narożniki).
     * Gdy null lub pusta — ściany traktowane niezależnie (brak łączenia blatów).
     *
     * <p>Każde połączenie opisuje parę ścian tworzących narożnik L.
     * Backend waliduje indeksy, typy ścian i duplikaty.</p>
     */
    @Valid
    private List<WallConnectionRequest> connections;
}
