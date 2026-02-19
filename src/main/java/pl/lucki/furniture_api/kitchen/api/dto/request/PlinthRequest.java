package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.plinth.FeetType;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthMaterialType;

/**
 * Request konfiguracji cokołu dla ściany kuchennej.
 * Cokół zakrywa nóżki szafek dolnych i słupków.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlinthRequest {

    /**
     * Czy cokół jest włączony dla tej ściany.
     * Domyślnie true dla ścian z szafkami dolnymi.
     */
    @Builder.Default
    private boolean enabled = true;

    /**
     * Typ nóżek (wpływa na wysokość cokołu).
     * Domyślnie 100mm.
     */
    @Builder.Default
    private FeetType feetType = FeetType.FEET_100;

    /**
     * Typ materiału cokołu.
     */
    @Builder.Default
    private PlinthMaterialType materialType = PlinthMaterialType.PVC;

    /**
     * Kod koloru cokołu.
     * Jeśli null - domyślny kolor materiału.
     */
    private String colorCode;

    /**
     * Cofnięcie cokołu od frontu szafki (mm).
     * Standardowo 30-50mm.
     */
    @Min(value = 10, message = "Plinth setback must be at least 10mm")
    @Max(value = 100, message = "Plinth setback cannot exceed 100mm")
    @Builder.Default
    private int setbackMm = 40;

    /**
     * Ręczne nadpisanie całkowitej długości cokołu (mm).
     * Jeśli null - obliczana automatycznie na podstawie szafek dolnych.
     */
    @Min(value = 100, message = "Plinth length must be at least 100mm")
    @Max(value = 6000, message = "Plinth length must be at most 6000mm")
    private Integer manualLengthMm;
}
