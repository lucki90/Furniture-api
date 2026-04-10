package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating project-level pricing settings (discount, override, notes). Markup percentages are defined
 * globally in user settings — not per project.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProjectPricingRequest {

    @NotNull
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    private BigDecimal discountPct;

    /**
     * Ręczne nadpisanie ceny końcowej. null = brak nadpisania, używana cena wyliczona po marżach i rabacie.
     */
    @DecimalMin("0.00")
    private BigDecimal manualPriceOverride;

    @Size(max = 2000)
    private String offerNotes;
}
