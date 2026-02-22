package pl.lucki.furniture_api.api.admin.price.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do utworzenia nowej pozycji cenowej.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceEntryCreateRequest {

    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    private String description;

    @NotBlank(message = "Unit is required")
    @Size(max = 50, message = "Unit must be at most 50 characters")
    private String unit;

    @Size(max = 10, message = "Currency must be at most 10 characters")
    @Builder.Default
    private String currency = "PLN";

    @NotNull(message = "Current price is required")
    @DecimalMin(value = "0.00", message = "Price must be at least 0.00")
    private BigDecimal currentPrice;

    private String sourceUrl;

    private String urlSelector;
}
