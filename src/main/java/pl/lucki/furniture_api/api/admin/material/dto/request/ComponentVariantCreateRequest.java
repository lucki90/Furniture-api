package pl.lucki.furniture_api.api.admin.material.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do utworzenia nowego wariantu komponentu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComponentVariantCreateRequest {

    @NotNull(message = "Component ID is required")
    private Long componentId;

    @NotBlank(message = "Model code is required")
    @Size(max = 100, message = "Model code must be at most 100 characters")
    private String modelCode;

    private String additionalInfo;

    @NotNull(message = "Price entry ID is required")
    private Long priceEntryId;

    @Size(max = 255, message = "Translation key must be at most 255 characters")
    private String translationKey;
}
