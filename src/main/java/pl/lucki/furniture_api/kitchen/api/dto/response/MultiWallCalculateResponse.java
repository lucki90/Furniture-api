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
     * Suma kosztów wszystkich komponentów.
     */
    private BigDecimal totalComponentCost;

    /**
     * Suma kosztów wszystkich prac.
     */
    private BigDecimal totalJobCost;

    /**
     * Całkowity koszt projektu (wszystkie ściany).
     */
    private BigDecimal totalProjectCost;
}
