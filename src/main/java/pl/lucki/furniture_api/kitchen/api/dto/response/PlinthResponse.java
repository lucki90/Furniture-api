package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.plinth.FeetType;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthMaterialType;

/**
 * Response z kalkulacji cokołu dla ściany kuchennej.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlinthResponse {

    /**
     * Czy cokół jest włączony dla tej ściany.
     */
    private boolean enabled;

    /**
     * Typ nóżek.
     */
    private FeetType feetType;

    /**
     * Wysokość nóżek w mm.
     */
    private int feetHeightMm;

    /**
     * Wysokość cokołu w mm (nóżki - 3mm).
     */
    private int plinthHeightMm;

    /**
     * Całkowita długość cokołu (suma wszystkich segmentów) w mm.
     */
    private int totalLengthMm;

    /**
     * Typ materiału cokołu.
     */
    private PlinthMaterialType materialType;

    /**
     * Kod koloru cokołu.
     */
    private String colorCode;

    /**
     * Cofnięcie od frontu (mm).
     */
    private int setbackMm;

    /**
     * Lista segmentów cokołu.
     */
    private List<PlinthSegmentResponse> segments;

    /**
     * Liczba segmentów.
     */
    private int segmentCount;

    /**
     * Czy cokół był automatycznie podzielony.
     */
    private boolean wasSplit;

    /**
     * Powód podziału.
     */
    private String splitReason;

    /**
     * Lista komponentów:
     * - Nóżki (FEET) - ilość = liczba szafek × 4
     * - Uchwyty mocujące cokół - ilość = liczba szafek × 2
     * - Łączniki segmentów (jeśli więcej niż 1 segment)
     */
    private List<ComponentDto> components;

    /**
     * Całkowita liczba nóżek.
     */
    private int totalFeetCount;

    /**
     * Całkowita liczba uchwytów mocujących.
     */
    private int totalMountingClipCount;

    /**
     * Całkowity koszt materiału cokołu.
     */
    private BigDecimal totalMaterialCost;

    /**
     * Całkowity koszt cięcia.
     */
    private BigDecimal totalCuttingCost;

    /**
     * Całkowity koszt komponentów (nóżki, uchwyty).
     */
    private BigDecimal totalComponentsCost;

    /**
     * Całkowity koszt.
     */
    private BigDecimal totalCost;
}
