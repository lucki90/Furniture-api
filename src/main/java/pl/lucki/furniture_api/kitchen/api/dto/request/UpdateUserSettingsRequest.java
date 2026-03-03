package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating user global settings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserSettingsRequest {

    @NotNull
    @Min(80)
    @Max(200)
    private Integer defaultPlinthHeightMm;

    @NotNull
    @Min(18)
    @Max(80)
    private Integer defaultCountertopThicknessMm;

    @NotNull
    @Min(0)
    @Max(150)
    private Integer defaultUpperFillerHeightMm;

    // Ustawienia obudowy szafek
    @NotNull
    @Min(400)
    @Max(700)
    private Integer defaultDistanceFromWallMm;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer defaultPlinthSetbackMm;

    @NotNull
    @Min(20)
    @Max(150)
    private Integer defaultFillerWidthMm;

    @NotNull
    @Min(0)
    @Max(20)
    private Integer defaultFrontGapMm;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer defaultSupportHeightReductionMm;

    @NotNull
    @Min(0)
    @Max(200)
    private Integer defaultSupportWidthReductionMm;
}
