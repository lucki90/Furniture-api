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
 * Request konfiguracji cokołu dla ściany kuchennej. Cokół zakrywa nóżki szafek dolnych i słupków.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlinthRequest {

    /**
     * Czy cokół jest włączony dla tej ściany. Domyślnie true dla ścian z szafkami dolnymi.
     */
    @Builder.Default
    private boolean enabled = true;

    /**
     * Kanoniczna wysokość cokołu w projekcie. Na tej podstawie dobierany jest model nóżek.
     * Domyślnie 100mm.
     */
    @Min(value = 90, message = "Plinth height must be at least 90mm")
    @Max(value = 170, message = "Plinth height must be at most 170mm")
    @Builder.Default
    private Integer heightMm = 100;

    /**
     * Opcjonalny model nóżek. Dla nowych requestów traktowany jako pole pochodne / kompatybilność wsteczna.
     *
     * @deprecated use {@link #heightMm}; feetType is now derived from the canonical plinth height.
     */
    @Deprecated
    @Builder.Default
    private FeetType feetType = FeetType.FEET_100;

    /**
     * Typ materiału cokołu.
     */
    @Builder.Default
    private PlinthMaterialType materialType = PlinthMaterialType.PVC;

    /**
     * Kod koloru cokołu. Jeśli null - domyślny kolor materiału.
     */
    private String colorCode;

    /**
     * Cofnięcie cokołu od frontu szafki (mm). Standardowo 30-50mm.
     */
    @Min(value = 10, message = "Plinth setback must be at least 10mm")
    @Max(value = 100, message = "Plinth setback cannot exceed 100mm")
    @Builder.Default
    private int setbackMm = 40;

    /**
     * Ręczne nadpisanie całkowitej długości cokołu (mm). Jeśli null - obliczana automatycznie na podstawie szafek
     * dolnych.
     */
    @Min(value = 100, message = "Plinth length must be at least 100mm")
    @Max(value = 6000, message = "Plinth length must be at most 6000mm")
    private Integer manualLengthMm;
}
