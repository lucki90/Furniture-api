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
}
