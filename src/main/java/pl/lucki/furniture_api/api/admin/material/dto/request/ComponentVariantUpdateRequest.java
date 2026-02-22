package pl.lucki.furniture_api.api.admin.material.dto.request;

import jakarta.validation.constraints.Size;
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

    private String additionalInfo;

    private Long priceEntryId;

    @Size(max = 255, message = "Translation key must be at most 255 characters")
    private String translationKey;

    private Boolean active;
}
