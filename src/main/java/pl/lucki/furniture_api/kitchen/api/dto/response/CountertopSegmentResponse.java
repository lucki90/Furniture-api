package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopEdgeType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopMaterialType;

/**
 * Pojedynczy segment blatu.
 * Blat może być podzielony na segmenty gdy:
 * - Przekracza maksymalną długość (4100mm)
 * - Jest przerwany przez słupek (TALL_CABINET)
 * - Łączy się w narożniku z innym blatem
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountertopSegmentResponse {

    /**
     * Indeks segmentu (0-based, od lewej do prawej).
     */
    private int segmentIndex;

    /**
     * Długość segmentu w mm.
     */
    private int lengthMm;

    /**
     * Głębokość segmentu w mm.
     */
    private int depthMm;

    /**
     * Grubość segmentu w mm.
     */
    private int thicknessMm;

    /**
     * Typ materiału.
     */
    private CountertopMaterialType materialType;

    /**
     * Kod koloru.
     */
    private String colorCode;

    /**
     * Pozycja X początku segmentu na ścianie (w mm).
     */
    private int positionX;

    /**
     * Pozycja Y segmentu (wysokość od podłogi w mm).
     * Dla szafek dolnych: wysokość szafki - grubość blatu.
     */
    private int positionY;

    /**
     * Typ łączenia po lewej stronie segmentu.
     */
    private CountertopJointType leftJointType;

    /**
     * Typ łączenia po prawej stronie segmentu.
     */
    private CountertopJointType rightJointType;

    /**
     * Typ wykończenia krawędzi przedniej.
     */
    private CountertopEdgeType frontEdgeType;

    /**
     * Typ wykończenia krawędzi lewej.
     */
    private CountertopEdgeType leftEdgeType;

    /**
     * Typ wykończenia krawędzi prawej.
     */
    private CountertopEdgeType rightEdgeType;

    /**
     * Typ wykończenia krawędzi tylnej.
     */
    private CountertopEdgeType backEdgeType;

    /**
     * Czy ten segment wymaga informacji dla użytkownika
     * (np. gdy został automatycznie podzielony z powodu przekroczenia max. długości).
     */
    private boolean hasUserNotice;

    /**
     * Komunikat dla użytkownika (jeśli hasUserNotice = true).
     */
    private String userNoticeKey;

    /**
     * Koszt materiału segmentu (powierzchnia × cena/m²).
     */
    private BigDecimal materialCost;

    /**
     * Koszt cięcia segmentu.
     */
    private BigDecimal cuttingCost;

    /**
     * Koszt oklejiny/wykończenia krawędzi.
     */
    private BigDecimal edgingCost;

    /**
     * Całkowity koszt segmentu.
     */
    private BigDecimal totalCost;
}
