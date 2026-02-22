package pl.lucki.furniture_api.api.admin.material.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do utworzenia nowego wariantu płyty.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardVariantCreateRequest {

    @NotNull(message = "Material ID is required")
    private Long materialId;

    @NotNull(message = "Thickness is required")
    @Min(value = 1, message = "Thickness must be at least 1 mm")
    private Integer thicknessMm;

    @NotBlank(message = "Color code is required")
    @Size(max = 100, message = "Color code must be at most 100 characters")
    private String colorCode;

    @Builder.Default
    private boolean varnished = false;

    @DecimalMin(value = "0.0", message = "Density must be positive")
    private BigDecimal densityKgDm3;

    @NotNull(message = "Price entry ID is required")
    private Long priceEntryId;

    @Size(max = 255, message = "Translation key must be at most 255 characters")
    private String translationKey;
}
