package pl.lucki.furniture_api.kitchen.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for user global settings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSettingsResponse {

    private Integer defaultPlinthHeightMm;
    private Integer defaultCountertopThicknessMm;
    private Integer defaultUpperFillerHeightMm;

    // Ustawienia obudowy szafek
    private Integer defaultDistanceFromWallMm;
    private Integer defaultPlinthSetbackMm;
    private Integer defaultFillerWidthMm;
    private Integer defaultFrontGapMm;
    private Integer defaultSupportHeightReductionMm;
    private Integer defaultSupportWidthReductionMm;
}
