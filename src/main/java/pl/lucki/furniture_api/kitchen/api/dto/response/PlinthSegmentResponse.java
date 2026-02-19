package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthMaterialType;

/**
 * Pojedynczy segment cokołu.
 * Cokół może być podzielony na segmenty gdy:
 * - Przekracza maksymalną długość (2800mm)
 * - Jest przerwany przez słupek
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlinthSegmentResponse {

    /**
     * Indeks segmentu (0-based, od lewej do prawej).
     */
    private int segmentIndex;

    /**
     * Długość segmentu w mm.
     */
    private int lengthMm;

    /**
     * Wysokość segmentu w mm (zależna od typu nóżek).
     */
    private int heightMm;

    /**
     * Typ materiału.
     */
    private PlinthMaterialType materialType;

    /**
     * Kod koloru.
     */
    private String colorCode;

    /**
     * Pozycja X początku segmentu na ścianie (w mm).
     */
    private int positionX;

    /**
     * Cofnięcie od frontu (w mm).
     */
    private int setbackMm;

    /**
     * Czy segment wymaga łącznika z poprzednim segmentem.
     */
    private boolean requiresJoint;

    /**
     * ID szafki, pod którą zaczyna się ten segment (pierwsza szafka).
     */
    private String startCabinetId;

    /**
     * ID szafki, pod którą kończy się ten segment (ostatnia szafka).
     */
    private String endCabinetId;

    /**
     * Liczba uchwytów mocujących w tym segmencie.
     * 2 uchwyty na każdą szafkę pokrytą tym segmentem.
     */
    private int mountingClipCount;

    /**
     * Koszt materiału segmentu.
     */
    private BigDecimal materialCost;

    /**
     * Koszt cięcia (jeśli z płyty).
     */
    private BigDecimal cuttingCost;

    /**
     * Całkowity koszt segmentu (bez uchwytów).
     */
    private BigDecimal totalCost;
}
