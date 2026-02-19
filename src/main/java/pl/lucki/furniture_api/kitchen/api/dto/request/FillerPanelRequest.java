package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.filler.FillerPanelType;

/**
 * Request dla pojedynczej blendy (panelu wypełniającego).
 * Blendy są dodawane ręcznie przez użytkownika.
 *
 * Ograniczenia:
 * - Minimalna szerokość: 20mm
 * - Maksymalna szerokość: 300mm
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FillerPanelRequest {

    /**
     * Typ blendy.
     */
    @NotNull(message = "Filler panel type is required")
    private FillerPanelType fillerType;

    /**
     * Szerokość blendy w mm.
     * Minimalna: 20mm, Maksymalna: 300mm.
     */
    @Min(value = 20, message = "Filler panel width must be at least 20mm")
    @Max(value = 300, message = "Filler panel width cannot exceed 300mm")
    private int widthMm;

    /**
     * Wysokość blendy w mm.
     * Jeśli null - automatycznie dopasowana do szafki.
     */
    @Min(value = 50, message = "Filler panel height must be at least 50mm")
    @Max(value = 2400, message = "Filler panel height cannot exceed 2400mm")
    private Integer heightMm;

    /**
     * Grubość blendy w mm.
     * Standardowo 18mm (taka sama jak korpus).
     */
    @Min(value = 16, message = "Filler panel thickness must be at least 16mm")
    @Max(value = 25, message = "Filler panel thickness cannot exceed 25mm")
    @Builder.Default
    private int thicknessMm = 18;

    /**
     * Pozycja X na ścianie w mm.
     * Blenda jest umieszczana względem lewej krawędzi ściany.
     */
    @Min(value = 0, message = "Position X cannot be negative")
    private int positionX;

    /**
     * Pozycja Y (wysokość od podłogi) w mm.
     * Dla blend dolnych: zazwyczaj taka sama jak positionY szafki.
     */
    @Min(value = 0, message = "Position Y cannot be negative")
    private int positionY;

    /**
     * ID szafki, przy której jest blenda (opcjonalne).
     * Pozwala automatycznie dopasować wymiary.
     */
    private String adjacentCabinetId;

    /**
     * Czy blenda jest po lewej stronie szafki.
     * true = lewa strona, false = prawa strona.
     */
    @Builder.Default
    private boolean leftSide = true;

    /**
     * Kod materiału blendy.
     * Jeśli null - taki sam jak korpus szafki.
     */
    private String materialCode;

    /**
     * Kod koloru blendy.
     * Jeśli null - taki sam jak korpus szafki.
     */
    private String colorCode;

    /**
     * Liczba oklejin na krótszych krawędziach (0-2).
     * 0 = brak, 1 = jedna strona, 2 = obie strony.
     */
    @Min(value = 0)
    @Max(value = 2)
    @Builder.Default
    private int veneerShortEdges = 1;

    /**
     * Liczba oklejin na dłuższych krawędziach (0-2).
     */
    @Min(value = 0)
    @Max(value = 2)
    @Builder.Default
    private int veneerLongEdges = 0;
}
