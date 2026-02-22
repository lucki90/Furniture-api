package pl.lucki.furniture_api.api.admin.material.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do masowej aktualizacji cen.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkPriceUpdateRequest {

    @NotEmpty(message = "At least one price update is required")
    @Valid
    private List<PriceUpdate> updates;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceUpdate {

        @NotNull(message = "Price entry ID is required")
        private Long priceEntryId;

        @NotNull(message = "New price is required")
        @DecimalMin(value = "0.00", message = "Price must be at least 0.00")
        private BigDecimal newPrice;
    }
}
