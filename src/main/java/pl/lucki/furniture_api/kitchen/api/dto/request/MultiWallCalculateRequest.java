package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;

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
     * Opcjonalna lista połączeń między ścianami (narożniki). Gdy null lub pusta — ściany traktowane niezależnie (brak
     * łączenia blatów).
     *
     * <p>Każde połączenie opisuje parę ścian tworzących narożnik L.
     * Backend waliduje indeksy, typy ścian i duplikaty.</p>
     */
    @Valid
    private List<WallConnectionRequest> connections;

    /**
     * Szerokość pomieszczenia w mm (opcjonalne). Używane do walidacji clearance dla wyspy: gdy odstęp wyspy do ściany
     * pomieszczenia &lt; 1067mm (NKBA 42") → soft warning. Null = clearance nie jest sprawdzane.
     */
    @Min(value = 1000, message = "ex.room.width.min")
    @Max(value = 20000, message = "ex.room.width.max")
    private Integer roomWidthMm;

    /**
     * Głębokość pomieszczenia w mm (opcjonalne). Jak {@code roomWidthMm} — używane do walidacji clearance dla wyspy.
     */
    @Min(value = 1000, message = "ex.room.depth.min")
    @Max(value = 20000, message = "ex.room.depth.max")
    private Integer roomDepthMm;

    /**
     * Nadpisanie kierunku słoja w projekcie (fronty, boki, płyty poziome). Puste pole — ustawienie użytkownika;
     * rozstrzyga {@code GrainDirectionResolver}.
     */
    private GrainDirections grainDirections;
}
