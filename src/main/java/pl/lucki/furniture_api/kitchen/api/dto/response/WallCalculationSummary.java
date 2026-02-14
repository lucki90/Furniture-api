package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Podsumowanie kalkulacji dla pojedynczej ściany.
 * Używane w odpowiedzi kalkulacji wielu ścian.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WallCalculationSummary {

    /**
     * Typ ściany.
     */
    private WallTypeEnum wallType;

    /**
     * Szerokość ściany w mm.
     */
    private int widthMm;

    /**
     * Wysokość ściany w mm.
     */
    private int heightMm;

    /**
     * Lista szafek z pozycjami i kosztami.
     */
    private List<CabinetSummary> cabinets;

    // ============ Layout summary ============

    /**
     * Liczba szafek na tej ścianie.
     */
    private int cabinetCount;

    /**
     * Użyta szerokość (szafki dolne).
     */
    private int usedWidthBottom;

    /**
     * Pozostała szerokość (szafki dolne).
     */
    private int remainingWidthBottom;

    /**
     * Użyta szerokość (szafki górne).
     */
    private int usedWidthTop;

    /**
     * Pozostała szerokość (szafki górne).
     */
    private int remainingWidthTop;

    /**
     * Czy wszystkie szafki mieszczą się na tej ścianie.
     */
    private boolean fits;

    // ============ Cost summary ============

    /**
     * Koszt desek dla tej ściany.
     */
    private BigDecimal boardCost;

    /**
     * Koszt komponentów dla tej ściany.
     */
    private BigDecimal componentCost;

    /**
     * Koszt pracy dla tej ściany.
     */
    private BigDecimal jobCost;

    /**
     * Całkowity koszt tej ściany.
     */
    private BigDecimal wallTotalCost;
}
