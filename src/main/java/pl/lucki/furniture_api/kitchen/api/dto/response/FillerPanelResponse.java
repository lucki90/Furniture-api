package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.filler.FillerPanelType;

/**
 * Response z kalkulacji pojedynczej blendy.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FillerPanelResponse {

    /**
     * Typ blendy.
     */
    private FillerPanelType fillerType;

    /**
     * Szerokość blendy w mm.
     */
    private int widthMm;

    /**
     * Wysokość blendy w mm.
     */
    private int heightMm;

    /**
     * Grubość blendy w mm.
     */
    private int thicknessMm;

    /**
     * Pozycja X na ścianie w mm.
     */
    private int positionX;

    /**
     * Pozycja Y (wysokość od podłogi) w mm.
     */
    private int positionY;

    /**
     * Kod materiału.
     */
    private String materialCode;

    /**
     * Kod koloru.
     */
    private String colorCode;

    /**
     * ID szafki, przy której jest blenda.
     */
    private String adjacentCabinetId;

    /**
     * Czy blenda jest po lewej stronie szafki.
     */
    private boolean leftSide;

    /**
     * Lista komponentów blendy:
     * - Oklejiny (VENEER)
     * - Łączniki (jeśli będą w przyszłości)
     */
    private List<ComponentDto> components;

    /**
     * Koszt materiału (płyty).
     */
    private BigDecimal materialCost;

    /**
     * Koszt cięcia.
     */
    private BigDecimal cuttingCost;

    /**
     * Koszt oklejiny.
     */
    private BigDecimal veneerCost;

    /**
     * Koszt komponentów (łączniki, jeśli będą).
     */
    private BigDecimal componentsCost;

    /**
     * Całkowity koszt blendy.
     */
    private BigDecimal totalCost;
}
