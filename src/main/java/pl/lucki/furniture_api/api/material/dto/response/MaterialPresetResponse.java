package pl.lucki.furniture_api.api.material.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialPresetResponse {

    private String code;
    private String translationKey;
    private String descriptionTranslationKey;
    private boolean defaultPreset;
    private int sortOrder;
    private boolean varnishedFront;
    private MaterialRequest materialRequest;
    private String backMaterial;
    private Integer backBoardThickness;
    private String backColor;
}
