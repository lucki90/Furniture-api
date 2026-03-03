package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Odpowiedź z kalkulacji projektu kuchni z wieloma ścianami. Zawiera szczegóły per ściana oraz zagregowane
 * podsumowanie.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MultiWallCalculateResponse {

    // ============ Per-wall details ============

    /**
     * Szczegóły kalkulacji dla każdej ściany.
     */
    private List<WallCalculationSummary> walls;

    // ============ Aggregated summary ============

    /**
     * Całkowita liczba ścian.
     */
    private int wallCount;

    /**
     * Całkowita liczba szafek we wszystkich ścianach.
     */
    private int totalCabinetCount;

    /**
     * Czy wszystkie szafki na wszystkich ścianach się mieszczą.
     */
    private boolean allFit;

    /**
     * Suma kosztów wszystkich desek.
     */
    private BigDecimal totalBoardCost;

    /**
     * Suma kosztów wszystkich komponentów (bez odpadu z cięcia płyt).
     */
    private BigDecimal totalComponentCost;

    /**
     * Suma kosztów odpadu z cięcia płyt.
     * Odpad jest już wliczony w totalProjectCost, ale wydzielony tu dla prezentacji UI
     * (checkbox "wlicz koszt odpadu z cięcia").
     */
    private BigDecimal totalWasteCost;

    /**
     * Suma kosztów wszystkich prac.
     */
    private BigDecimal totalJobCost;

    /**
     * Suma kosztów wszystkich obudów bocznych.
     * Wliczona w totalProjectCost (przez wallTotalCost z każdej ściany).
     */
    private BigDecimal totalEnclosureCost;

    /**
     * Suma kosztów blend górnych (listwy nad szafkami wiszącymi).
     */
    private BigDecimal totalUpperFillerCost;

    /**
     * Całkowity koszt projektu (wszystkie ściany, z odpadem, z obudowami, z blendą górną).
     * Równanie: totalBoardCost + totalComponentCost + totalWasteCost + totalJobCost
     *           + totalEnclosureCost + totalUpperFillerCost ≈ totalProjectCost.
     */
    private BigDecimal totalProjectCost;
}
