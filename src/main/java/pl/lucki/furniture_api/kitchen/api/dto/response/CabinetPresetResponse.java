package pl.lucki.furniture_api.kitchen.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

/**
 * Preset szafki. Nazwa własnego presetu w {@code name}; wbudowany ma {@code translationKey} (kategoria
 * {@code CABINET_PRESET}). Konfiguracja w kształcie szafki projektu — front stosuje ją jak edycję szafki.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CabinetPresetResponse {

    private Long id;
    private String name;
    private String translationKey;
    /** Wbudowany — tylko do odczytu. */
    private boolean system;
    private KitchenCabinetTypeEnum kitchenCabinetType;
    private int widthMm;
    private int heightMm;
    private int depthMm;
    private CabinetPlacementResponse cabinet;
}
