package pl.lucki.furniture_api.api.admin.material.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do aktualizacji wariantu pracy.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobVariantUpdateRequest {

    @Size(max = 100, message = "Variant code must be at most 100 characters")
    private String variantCode;

    @Size(max = 50, message = "Unit must be at most 50 characters")
    private String unit;

    private Long materialId;

    @Min(value = 1, message = "Thickness threshold must be at least 1 mm")
    private Integer thicknessThresholdMm;

    private Long priceEntryId;

    @Size(max = 255, message = "Translation key must be at most 255 characters")
    private String translationKey;

    private Boolean active;
}
