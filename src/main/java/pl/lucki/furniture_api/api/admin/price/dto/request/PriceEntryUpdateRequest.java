package pl.lucki.furniture_api.api.admin.price.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do aktualizacji pozycji cenowej. Wszystkie pola opcjonalne - aktualizowane tylko te, które są podane.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceEntryUpdateRequest {

    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    private String description;

    // null/pominięte = brak zmiany; podane musi zawierać znak niebędący białym znakiem (null jest pomijany przez @Pattern)
    @Pattern(regexp = "(?s)(?U).*\\S.*", message = "ex.price.entry.unit.blank")
    @Size(max = 50, message = "Unit must be at most 50 characters")
    private String unit;

    @Size(max = 10, message = "Currency must be at most 10 characters")
    private String currency;

    @DecimalMin(value = "0.00", message = "Price must be at least 0.00")
    private BigDecimal currentPrice;

    private String sourceUrl;

    private String urlSelector;

    private Boolean isActive;
}
