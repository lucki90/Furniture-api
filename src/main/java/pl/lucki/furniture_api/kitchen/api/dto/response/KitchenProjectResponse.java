package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Odpowiedź z kalkulacji całego projektu kuchni. Zawiera layout szafek oraz podsumowanie kosztów.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenProjectResponse {

    // ============ Layout ============

    /**
     * Wymiary ściany.
     */
    private WallSummary wall;

    /**
     * Lista szafek z pozycjami i kosztami.
     */
    private List<CabinetSummary> cabinets;

    // ============ Podsumowanie layoutu ============

    /**
     * Użyta szerokość na ścianie (suma szerokości szafek dolnych).
     */
    private int usedWidthBottom;

    /**
     * Pozostała szerokość na ścianie (dla szafek dolnych).
     */
    private int remainingWidthBottom;

    /**
     * Użyta szerokość dla szafek górnych.
     */
    private int usedWidthTop;

    /**
     * Pozostała szerokość dla szafek górnych.
     */
    private int remainingWidthTop;

    /**
     * Czy wszystkie szafki mieszczą się na ścianie.
     */
    private boolean fits;

    // ============ Podsumowanie kosztów ============

    /**
     * Suma kosztów wszystkich desek.
     */
    private BigDecimal totalBoardCost;

    /**
     * Suma kosztów wszystkich komponentów.
     */
    private BigDecimal totalComponentCost;

    /**
     * Suma kosztów wszystkich prac.
     */
    private BigDecimal totalJobCost;

    /**
     * Całkowity koszt projektu.
     */
    private BigDecimal totalProjectCost;
}
