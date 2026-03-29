package pl.lucki.furniture_api.api.admin.material.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do aktualizacji wariantu komponentu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComponentVariantUpdateRequest {

    @Size(max = 100, message = "Model code must be at most 100 characters")
    private String modelCode;

    @Size(max = 500, message = "Additional info must be at most 500 characters")
    private String additionalInfo;

    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal currentPrice;

    @Size(max = 255, message = "Translation key must be at most 255 characters")
    private String translationKey;

    private Boolean active;
}
