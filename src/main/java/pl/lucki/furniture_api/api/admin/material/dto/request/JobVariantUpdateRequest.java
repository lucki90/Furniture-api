package pl.lucki.furniture_api.api.admin.material.dto.request;

import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do aktualizacji wariantu pracy. Tylko cena może być zmieniona — pozostałe pola są ściśle powiązane z logiką
 * kalkulacji.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobVariantUpdateRequest {

    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal currentPrice;
}
