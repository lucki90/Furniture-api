package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopMaterialType;

/**
 * Response z kalkulacji blatu dla ściany kuchennej.
 * Zawiera listę segmentów blatu oraz podsumowanie kosztów.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountertopResponse {

    /**
     * Czy blat jest włączony dla tej ściany.
     */
    private boolean enabled;

    /**
     * Całkowita długość blatu (suma wszystkich segmentów) w mm.
     */
    private int totalLengthMm;

    /**
     * Głębokość blatu w mm.
     */
    private int depthMm;

    /**
     * Grubość blatu w mm.
     */
    private int thicknessMm;

    /**
     * Typ materiału blatu.
     */
    private CountertopMaterialType materialType;

    /**
     * Kod koloru blatu.
     */
    private String colorCode;

    /**
     * Lista segmentów blatu.
     * Blat może być podzielony na wiele segmentów.
     */
    private List<CountertopSegmentResponse> segments;

    /**
     * Liczba segmentów.
     */
    private int segmentCount;

    /**
     * Czy blat był automatycznie podzielony
     * (np. z powodu przekroczenia max. długości lub przerwania przez słupek).
     */
    private boolean wasSplit;

    /**
     * Powód podziału (jeśli wasSplit = true).
     */
    private String splitReason;

    /**
     * Lista komponentów związanych z blatem:
     * - Śruby łączeniowe (jeśli więcej niż 1 segment)
     * - Oklejiny krawędzi
     * - Listewki łączeniowe (jeśli jointType = ALUMINUM_STRIP)
     */
    private List<ComponentDto> components;

    /**
     * Całkowity koszt materiału.
     */
    private BigDecimal totalMaterialCost;

    /**
     * Całkowity koszt cięcia.
     */
    private BigDecimal totalCuttingCost;

    /**
     * Całkowity koszt oklejiny.
     */
    private BigDecimal totalEdgingCost;

    /**
     * Całkowity koszt komponentów (śruby, listewki).
     */
    private BigDecimal totalComponentsCost;

    /**
     * Całkowity koszt blatu.
     */
    private BigDecimal totalCost;
}
